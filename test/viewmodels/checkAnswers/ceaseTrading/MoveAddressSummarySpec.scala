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
import pages.ceaseTrading.MoveAddressPage
import play.api.test.Helpers.stubMessages

import java.time.LocalDate

class MoveAddressSummarySpec extends SpecBase {

  private val msgs = stubMessages()

  "MoveAddressSummary" - {

    "must return no rows when the move address answer does not exist" in {
      val result = MoveAddressSummary.row(emptyUserAnswers)(msgs)

      result mustBe empty
    }

    "must return one row when the move address answer exists" in {
      val moveAddressDate = LocalDate.of(1990, 5, 10)

      val userAnswers = emptyUserAnswers
        .set(MoveAddressPage, moveAddressDate)
        .success
        .value

      val result     = MoveAddressSummary.row(userAnswers)(msgs)
      val actionItem = result.head.actions.value.items.head

      result.head.value.content.toString  must include("10 May 1990")
      result.head.key.content.toString    must include(msgs("ceaseTrading.moveAddress.checkYourAnswersLabel"))
      actionItem.href mustBe controllers.ceaseTrading.routes.MoveAddressController
        .onPageLoad(userAnswersId, CheckMode)
        .url
      actionItem.content.toString         must include(msgs("site.change"))
      actionItem.visuallyHiddenText.value must include(msgs("ceaseTrading.moveAddress.change.hidden"))
      actionItem.attributes("id")         must include("move-address-date")

    }
  }
}
