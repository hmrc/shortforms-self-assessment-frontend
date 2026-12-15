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

package models.errors

import models.JourneyType

import org.xml.sax.SAXParseException

enum IFormsSubmissionException(msg: String) extends RuntimeException(msg) {

  case IncompleteAnswersException(journeyId: String, journeyType: JourneyType, msg: String)
      extends IFormsSubmissionException(msg)

  case MissingSessionIdException(journeyId: String, journeyType: JourneyType)
      extends IFormsSubmissionException("Request has no session ID")

  case PayloadValidationException(underlying: SAXParseException)
      extends IFormsSubmissionException(underlying.getMessage)
}
