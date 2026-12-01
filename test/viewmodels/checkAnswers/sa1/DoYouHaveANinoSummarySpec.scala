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
import pages.sa1.DoYouHaveANinoPage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text

class DoYouHaveANinoSummarySpec extends SpecBase {
  private given Messages = play.api.test.Helpers.stubMessages()

  "DoYouHaveANinoSummary" - {
    "when the answer is present" - {
      "must return a SummaryListRow with 'yes' text and change link" in {

        val userAnswers = emptyUserAnswers.set(DoYouHaveANinoPage, true).success.value

        val row = DoYouHaveANinoSummary.rows(userAnswers).value

        row.head.key.content.asHtml.toString() mustEqual "sa1.doYouHaveANino.checkYourAnswersLabel"

        val contentString = row.head.value.content.asInstanceOf[Text].asHtml.toString()
        contentString mustEqual "site.yes"

        row.head.actions.get.items.size mustEqual 1
        row.head.actions.get.items.head.href mustEqual controllers.sa1.routes.DoYouHaveANinoController
          .onPageLoad(userAnswersId, CheckMode)
          .url
        row.head.actions.get.items.head.content.asHtml.toString() must include("site.change")
        row.head.actions.get.items.head.visuallyHiddenText.value mustEqual "sa1.doYouHaveANino.change.hidden"
        row.head.actions.get.items.head.attributes("id") mustBe "national-insurance-number-yes-no"

      }

      "must return a SummaryListRow with 'no' text and change link" in {

        val userAnswers = emptyUserAnswers.set(DoYouHaveANinoPage, false).success.value

        val row = DoYouHaveANinoSummary.rows(userAnswers).value

        row.head.key.content.asHtml.toString() mustEqual "sa1.doYouHaveANino.checkYourAnswersLabel"

        val contentString = row.head.value.content.asInstanceOf[Text].asHtml.toString()
        contentString mustEqual "site.no"

        row.head.actions.get.items.size mustEqual 1
        row.head.actions.get.items.head.href mustEqual controllers.sa1.routes.DoYouHaveANinoController
          .onPageLoad(userAnswersId, CheckMode)
          .url
        row.head.actions.get.items.head.content.asHtml.toString() must include("site.change")
        row.head.actions.get.items.head.visuallyHiddenText.value mustEqual "sa1.doYouHaveANino.change.hidden"
        row.head.actions.get.items.head.attributes("id") mustBe "national-insurance-number-yes-no"

      }
    }

    "when the answer is not present" - {
      "must return None" in {

        DoYouHaveANinoSummary.rows(emptyUserAnswers).isEmpty mustEqual true
      }
    }
  }
}
