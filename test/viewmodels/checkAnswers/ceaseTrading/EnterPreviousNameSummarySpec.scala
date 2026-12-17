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
import pages.ceaseTrading.EnterPreviousNamePage
import play.api.test.Helpers.stubMessages

class EnterPreviousNameSummarySpec extends SpecBase {

  private val msgs = stubMessages()

  "EnterPreviousNameSummary" - {

    "must return no row when the previous name has not been provided" in {
      val result =
        EnterPreviousNameSummary.row(emptyUserAnswers)(msgs)

      result mustBe empty
    }

    "must return a populated row when the previous name answer exists" in {
      val previousName = "scott"

      val userAnswers =
        emptyUserAnswers
          .set(EnterPreviousNamePage, previousName)
          .success
          .value

      val result =
        EnterPreviousNameSummary.row(userAnswers)(msgs)

      result.value.key.content.toString   must include(msgs("ceaseTrading.enterPreviousName.checkYourAnswersLabel"))
      result.value.value.content.toString must include(previousName)

      val actionItem = result.value.actions.get.items

      actionItem.head.content.toString must include(msgs("site.change"))
      actionItem.head.visuallyHiddenText.value mustBe msgs("ceaseTrading.enterPreviousName.change.hidden")
      actionItem.head.attributes("id") mustBe "enter-previous-name"

      val expectedUrl =
        controllers.ceaseTrading.routes.EnterPreviousNameController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      actionItem.head.href mustBe expectedUrl
    }
  }
}
