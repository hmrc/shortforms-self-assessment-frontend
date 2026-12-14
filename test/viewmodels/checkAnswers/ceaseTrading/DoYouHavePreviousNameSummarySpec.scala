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
import pages.ceaseTrading.DoYouHavePreviousNamePage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text

class DoYouHavePreviousNameSummarySpec extends SpecBase with LoneElement {
  private given Messages = play.api.test.Helpers.stubMessages()

  "DoYouHavePreviousNameSummary" - {
    "when the answer is present" - {
      "must return a SummaryListRow with 'yes' text and change link" in {

        val userAnswers = emptyUserAnswers.set(DoYouHavePreviousNamePage, true).success.value

        val row = DoYouHavePreviousNameSummary.row(userAnswers).value

        row.key.content.asHtml.toString() mustEqual "ceaseTrading.doYouHavePreviousName.checkYourAnswersLabel"

        val contentString = row.value.content.asInstanceOf[Text].asHtml.toString()
        contentString mustEqual "site.yes"

        val actionItem = row.actions.get.items.loneElement
        actionItem.href mustEqual controllers.ceaseTrading.routes.DoYouHavePreviousNameController
          .onPageLoad(userAnswersId, CheckMode)
          .url

        actionItem.content.asHtml.toString() must include("site.change")
        actionItem.visuallyHiddenText.value mustEqual "ceaseTrading.doYouHavePreviousName.change.hidden"
        actionItem.attributes("id")          must include("do-you-have-previous-name")

      }

      "must return a SummaryListRow with 'no' text and change link" in {

        val userAnswers = emptyUserAnswers.set(DoYouHavePreviousNamePage, false).success.value

        val row = DoYouHavePreviousNameSummary.row(userAnswers).value

        row.key.content.asHtml.toString() mustEqual "ceaseTrading.doYouHavePreviousName.checkYourAnswersLabel"

        val contentString = row.value.content.asInstanceOf[Text].asHtml.toString()
        contentString mustEqual "site.no"

        val actionItem = row.actions.get.items.loneElement
        actionItem.href mustEqual controllers.ceaseTrading.routes.DoYouHavePreviousNameController
          .onPageLoad(userAnswersId, CheckMode)
          .url

        actionItem.content.asHtml.toString() must include("site.change")
        actionItem.visuallyHiddenText.value mustEqual "ceaseTrading.doYouHavePreviousName.change.hidden"
        actionItem.attributes("id")          must include("do-you-have-previous-name")

      }
    }

    "when the answer is not present" - {
      "must return None" in {

        DoYouHavePreviousNameSummary.row(emptyUserAnswers).isEmpty mustEqual true
      }
    }
  }
}
