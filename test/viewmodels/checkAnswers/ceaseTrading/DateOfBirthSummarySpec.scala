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

package viewmodels.checkAnswers.ceaseTrading

import base.SpecBase
import models.CheckMode
import org.scalatest.LoneElement
import pages.ceaseTrading.DateOfBirthPage
import play.api.test.Helpers.stubMessages

import java.time.LocalDate

class DateOfBirthSummarySpec extends SpecBase with LoneElement {

  private val msgs = stubMessages()

  "DateOfBirthSummary" - {

    "must return no rows when the date of birth answer does not exist" in {
      val result = DateOfBirthSummary.row(emptyUserAnswers)(msgs)

      result mustBe empty
    }

    "must return one row when the date of birth answer exists" in {
      val dateOfBirth = LocalDate.of(1990, 5, 10)

      val userAnswers = emptyUserAnswers
        .set(DateOfBirthPage, dateOfBirth)
        .success
        .value

      val result = DateOfBirthSummary.row(userAnswers)(msgs).value

      result.value.content.toString must include("10 May 1990")
      result.key.content.toString   must include(msgs("ceaseTrading.dateOfBirth.checkYourAnswersLabel"))

      val actionItem = result.actions.value.items.loneElement
      actionItem.href mustBe controllers.ceaseTrading.routes.DateOfBirthController
        .onPageLoad(userAnswersId, CheckMode)
        .url
      actionItem.content.toString         must include(msgs("site.change"))
      actionItem.visuallyHiddenText.value must include(msgs("ceaseTrading.dateOfBirth.change.hidden"))
      actionItem.attributes("id")         must include("date-of-birth")
    }
  }
}
