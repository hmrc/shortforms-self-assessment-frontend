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

import org.w3c.dom.{Document, Element}
import utils.DateTimeFormats

import java.io.StringWriter
import java.time.ZonedDateTime
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import javax.xml.transform.{OutputKeys, TransformerFactory}

object IFormsEnvelope {

  private val EnvelopeNamespace = "http://www.hmrc.gov.uk/iforms-channel/submission/envelope/request/1"
  private val VendorId          = "9998"
  private val VendorName        = "vendorName"
  private val ProductName       = "Short Form Portal Application"
  private val ProductVersion    = "1"
  private val Language          = "eng"

  def envelopeDocument(
    shortForm: Document,
    credentialId: String,
    createdAt: ZonedDateTime,
    userType: String
  ): Document = {
    val doc      = newDocument()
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

  def newDocument(): Document = {
    val factory = DocumentBuilderFactory.newInstance()
    factory.setNamespaceAware(true)
    factory.newDocumentBuilder().newDocument()
  }

  def child(doc: Document, parent: Element, name: String, text: String = ""): Element = {
    val element = doc.createElementNS(parent.getNamespaceURI, name)
    if (text.nonEmpty) element.setTextContent(text)
    parent.appendChild(element)
    element
  }

  def serialise(doc: Document): String = {
    val transformer = TransformerFactory.newInstance().newTransformer()
    transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
    transformer.setOutputProperty(OutputKeys.INDENT, "yes")
    val writer      = new StringWriter()
    transformer.transform(new DOMSource(doc), new StreamResult(writer))
    writer.toString
  }
}
