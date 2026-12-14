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

import models.{CheckMode, UserAnswers}
import models.ceaseTrading.WhyStopSelfEmployment
import pages.ceaseTrading.WhyStopSelfEmploymentPage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object WhyStopSelfEmploymentSummary {

  def rows(answers: UserAnswers)(implicit messages: Messages): Option[Seq[SummaryListRow]] =
    answers.get(WhyStopSelfEmploymentPage).map { answer =>
      val value = answer match {
        case WhyStopSelfEmployment.NoLongerSelfEmployed =>
          messages("ceaseTrading.whyStopSelfEmployment.radio.noLongerSelfEmployed")

        case WhyStopSelfEmployment.NeverBeenSelfEmployed =>
          messages("ceaseTrading.whyStopSelfEmployment.radio.neverBeenSelfEmployed")
      }

      Seq(
        SummaryListRowViewModel(
          key = "ceaseTrading.whyStopSelfEmployment.checkYourAnswersLabel",
          value = ValueViewModel(Text(value)),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
                .onPageLoad(answers.id, CheckMode)
                .url
            )
              .withVisuallyHiddenText(
                messages("ceaseTrading.whyStopSelfEmployment.change.hidden")
              )
              .withAttribute("id" -> "why-stop-self-employment")
          )
        )
      )
    }
}
