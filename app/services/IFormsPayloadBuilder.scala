/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package services

import com.google.inject.{Inject, Singleton}
import org.w3c.dom.{Document, Element}
import play.api.Logging
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.auth.core.AffinityGroup.Agent
import utils.DateTimeFormats

import java.io.StringWriter
import java.time.{Clock, Instant}
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import javax.xml.transform.{OutputKeys, TransformerFactory}
import scala.util.Try

@Singleton
class IFormsPayloadBuilder @Inject() (
  clock: Clock,
  validator: IFormsXmlValidator
) extends Logging {
  import IFormsPayloadBuilder.*

  private val factory = DocumentBuilderFactory.newInstance()
  factory.setNamespaceAware(true)
  private val builder = factory.newDocumentBuilder()

  private val transformer = TransformerFactory.newInstance().newTransformer()
  transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
  transformer.setOutputProperty(OutputKeys.INDENT, "yes")

  /** @param formId
    *   "SA1", "CWF1ST", or "CeaseTrading"
    * @param credId
    *   short for "credential ID", also known as "internal ID"
    */
  def build(
    formId: String,
    sessionId: String,
    credId: String,
    affinityGroup: AffinityGroup,
    data: Seq[(String, String)]
  ): Try[String] = {
    val submittedAt = clock.instant()
    val shortForm   = shortFormDocument(formId, sessionId, submittedAt, data)
    val userType    = if affinityGroup == Agent then "Agent" else "Other"
    val envelope    = envelopeDocument(shortForm, credId, submittedAt, userType)

    validator.validate(envelope).map { _ =>
      val xml = serialise(envelope)
      logger.info(s"[IFormsPayloadBuilder][build] generated IForms XML payload:\n$xml")
      xml
    }
  }

  private def shortFormDocument(
    formId: String,
    sessionId: String,
    submittedAt: Instant,
    data: Seq[(String, String)]
  ): Document = {
    val doc  = builder.newDocument()
    val root = doc.createElementNS(ShortFormNamespace, "ShortForm")
    root.setAttribute("ShortForm_ID", formId)
    doc.appendChild(root)

    val metaData = child(doc, root, "MetaData")
    child(doc, metaData, "WelshLanguage", "false")
    child(doc, metaData, "Submitted_Date", DateTimeFormats.xmlDateTimeFormat.format(submittedAt))
    child(doc, metaData, "Session_ID", sessionId)

    val submittedData = child(doc, root, "SubmittedData")
    for (name, value) <- data do
      val item = child(doc, submittedData, "DataItem", value)
      item.setAttribute("Name", name)

    doc
  }

  private def envelopeDocument(
    shortForm: Document,
    credentialId: String,
    createdAt: Instant,
    userType: String
  ): Document = {
    val doc      = builder.newDocument()
    val envelope = doc.createElementNS(EnvelopeNamespace, "Envelope")
    doc.appendChild(envelope)

    val header    = child(doc, envelope, "Header")
    val client    = child(doc, header, "Client")
    val vendor    = child(doc, client, "Vendor")
    child(doc, vendor, "ID", VendorId)
    child(doc, vendor, "Name", VendorName)
    val product   = child(doc, client, "Product")
    child(doc, product, "Name", ProductName)
    child(doc, product, "Version", ProductVersion)
    val submitter = child(doc, header, "Submitter")
    child(doc, submitter, "UserType", userType)
    child(doc, submitter, "CredentialID", credentialId)
    child(doc, header, "Language", Language)
    child(doc, header, "DateCreated", DateTimeFormats.xmlDateTimeFormat.format(createdAt))

    val body = child(doc, envelope, "Body")
    body.appendChild(doc.importNode(shortForm.getDocumentElement, true))

    doc
  }

  private def child(doc: Document, parent: Element, name: String, text: String = ""): Element =
    val element = doc.createElementNS(parent.getNamespaceURI, name)
    if (text.nonEmpty) element.setTextContent(text)
    parent.appendChild(element)
    element

  private def serialise(doc: Document): String =
    val writer = new StringWriter()
    transformer.transform(new DOMSource(doc), new StreamResult(writer))
    writer.toString
}

object IFormsPayloadBuilder {
  private val EnvelopeNamespace  = "http://www.hmrc.gov.uk/iforms-channel/submission/envelope/request/1"
  private val ShortFormNamespace = "http://www.hmrc.gov.uk/iforms-channel/shortform/1"
  private val VendorId           = "9998"
  private val VendorName         = "vendorName"
  private val ProductName        = "Short Form Portal Application"
  private val ProductVersion     = "1"
  private val Language           = "eng"
}
