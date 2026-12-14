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
import models.ceaseTrading.WhyStopSelfEmployment
import pages.ceaseTrading.WhyStopSelfEmploymentPage
import play.api.test.Helpers.stubMessages
import org.scalatest.LoneElement.convertToCollectionLoneElementWrapper

class WhyStopSelfEmploymentSummarySpec extends SpecBase {

  private val msgs = stubMessages()

  "WhyStopSelfEmploymentSummary" - {

    "must return no rows when whyStopSelfEmployment answer does not exist" in {
      val result =
        WhyStopSelfEmploymentSummary.rows(emptyUserAnswers)(msgs)

      result mustBe empty
    }

    "must return one row and one action item when the answer is NoLongerSelfEmployed" in {
      val userAnswers =
        emptyUserAnswers
          .set(WhyStopSelfEmploymentPage, WhyStopSelfEmployment.NoLongerSelfEmployed)
          .success
          .value

      val result =
        WhyStopSelfEmploymentSummary.rows(userAnswers)(msgs).value

      result must have size 1

      result.head.value.content.toString must include(
        msgs("ceaseTrading.whyStopSelfEmployment.radio.noLongerSelfEmployed")
      )

      val expectedUrl =
        controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      val actionItem = result.head.actions.value.items.loneElement
      actionItem.href mustBe expectedUrl
    }

    "must return one row and one action item when the answer is NeverBeenSelfEmployed" in {
      val userAnswers =
        emptyUserAnswers
          .set(WhyStopSelfEmploymentPage, WhyStopSelfEmployment.NeverBeenSelfEmployed)
          .success
          .value

      val result =
        WhyStopSelfEmploymentSummary.rows(userAnswers)(msgs).value

      result must have size 1

      result.head.value.content.toString must include(
        msgs("ceaseTrading.whyStopSelfEmployment.radio.neverBeenSelfEmployed")
      )

      val expectedUrl =
        controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      val actionItem = result.head.actions.value.items.loneElement
      actionItem.href mustBe expectedUrl
    }
  }
}
