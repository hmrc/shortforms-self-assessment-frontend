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
import org.scalatest.LoneElement.convertToCollectionLoneElementWrapper
import pages.ceaseTrading.TradePage
import play.api.test.Helpers.stubMessages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text

class TradeSummarySpec extends SpecBase {

  private val msgs = stubMessages()

  "TradeSummary" - {

    "must return no rows when trade answer does not exist" in {
      val result =
        TradeSummary.rows(emptyUserAnswers)(msgs)

      result mustBe empty
    }

    "must return one row and one action item when trade answer exists" in {
      val trade = "Selling goods and services"

      val userAnswers =
        emptyUserAnswers
          .set(TradePage, trade)
          .success
          .value

      val result =
        TradeSummary.rows(userAnswers)(msgs).value

      result must have size 1

      result.head.value.content mustBe Text(trade)

      val expectedUrl =
        controllers.ceaseTrading.routes.TradeController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      val actionItem = result.head.actions.value.items.loneElement

      actionItem.href mustBe expectedUrl
    }
  }
}
