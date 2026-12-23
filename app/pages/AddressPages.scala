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

package pages

import models.UserAnswers
import models.address.ConfirmedAddress
import pages.cwf1.IsBusinessAddressSameAsHomeAddressPage
import play.api.libs.json.JsPath

import scala.util.{Success, Try}

case object AgentAddressPage extends QuestionPage[ConfirmedAddress] {
  override def path: JsPath = JsPath \ toString

  override def toString: String = "agentAddress"
}

case object HomeAddressPage extends QuestionPage[ConfirmedAddress] {
  override def path: JsPath = JsPath \ toString

  override def toString: String = "homeAddress"

  override def cleanup(
    value: Option[ConfirmedAddress],
    userAnswers: UserAnswers
  ): Try[UserAnswers] =
    value match {
      case Some(homeAddress) =>
        if (userAnswers.get(IsBusinessAddressSameAsHomeAddressPage).contains(true)) {
          userAnswers.set(BusinessAddressPage, homeAddress)
        } else {
          Success(userAnswers)
        }

      case None =>
        super.cleanup(value, userAnswers)
    }
}

case object PreviousHomeAddressPage extends QuestionPage[ConfirmedAddress] {
  override def path: JsPath = JsPath \ toString

  override def toString: String = "previousHomeAddress"
}

case object BusinessAddressPage extends QuestionPage[ConfirmedAddress] {
  override def path: JsPath = JsPath \ toString

  override def toString: String = "businessAddress"
}

case object PersonOrFirmAddressPage extends QuestionPage[ConfirmedAddress] {
  override def path: JsPath = JsPath \ toString

  override def toString: String = "personOrFirmAddress"
}
