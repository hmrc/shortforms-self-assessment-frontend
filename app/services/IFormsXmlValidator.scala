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
import models.errors.IFormsSubmissionException.PayloadValidationException
import org.w3c.dom.Document
import org.xml.sax.{ErrorHandler, SAXParseException}

import javax.xml.XMLConstants
import javax.xml.transform.dom.DOMSource
import javax.xml.validation.SchemaFactory
import scala.util.Try

@Singleton
class IFormsXmlValidator @Inject() {

  private val schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)

  private val errorHandler = new ErrorHandler {
    def warning(e: SAXParseException): Unit    = ()
    def error(e: SAXParseException): Unit      = throw PayloadValidationException(e)
    def fatalError(e: SAXParseException): Unit = throw PayloadValidationException(e)
  }

  private val validator = schemaFactory
    .newSchema(getClass.getResource("/iforms/iforms-envelope.xsd"))
    .newValidator()
  validator.setErrorHandler(errorHandler)

  /** @throws PayloadValidationException on schema mismatch */
  def validate(shortForm: Document): Try[Unit] = Try(validator.validate(new DOMSource(shortForm)))
}
