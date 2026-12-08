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

package viewmodels.checkAnswers.sa1

import base.SpecBase
import models.CheckMode
import org.scalatest.LoneElement
import pages.sa1.{DoYouHaveANinoPage, EnterNationalInsuranceNumberPage}
import play.api.test.Helpers.stubMessages

class EnterNationalInsuranceNumberSummarySpec extends SpecBase with LoneElement {

  private val msgs = stubMessages()

  "EnterNationalInsuranceNumberSummary" - {

    "must return no row when the user does not have a NINO" in {
      val result =
        EnterNationalInsuranceNumberSummary.row(emptyUserAnswers)(msgs)

      result mustBe Seq.empty
    }

    "must return one row when enterNationalInsuranceNumber answers exist" in {
      val enterNationalInsuranceNumber = "NM772208B"

      val userAnswers =
        emptyUserAnswers
          .set(DoYouHaveANinoPage, true)
          .success
          .value
          .set(EnterNationalInsuranceNumberPage, enterNationalInsuranceNumber)
          .success
          .value

      val result =
        EnterNationalInsuranceNumberSummary.row(userAnswers)(msgs)

      result                             must have size 1
      result.head.value.content.toString must include(enterNationalInsuranceNumber)

      val expectedUrl =
        controllers.sa1.routes.EnterNationalInsuranceNumberController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      val actionItem = result.head.actions.value.items.loneElement
      actionItem.href mustBe expectedUrl
    }

    "must show Enter information link when the user has a NINO but has not entered it" in {
      val userAnswers =
        emptyUserAnswers
          .set(DoYouHaveANinoPage, true)
          .success
          .value

      val result =
        EnterNationalInsuranceNumberSummary.row(userAnswers)(msgs)

      result                             must have size 1
      result.head.value.content.toString must include(msgs("site.enterInformation"))
      result.head.value.content.toString must include(
        controllers.sa1.routes.EnterNationalInsuranceNumberController
          .onPageLoad(userAnswers.id, CheckMode)
          .url
      )
    }
  }
}
