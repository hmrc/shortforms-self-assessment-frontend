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

import controllers.routes
import models.{CheckMode, UserAnswers}
import pages.ceaseTrading.SelfEmploymentStopDatePage
import play.api.i18n.{Lang, Messages}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import utils.DateTimeFormats.dateTimeFormat
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

import java.time.format.DateTimeFormatter

object SelfEmploymentStopDateSummary  {

  private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy")
  
  def row(answers: UserAnswers)(implicit messages: Messages): Seq[SummaryListRow] =
    answers.get(SelfEmploymentStopDatePage).toSeq.map {
      answer =>
        SummaryListRowViewModel(
          key = "ceaseTrading.selfEmploymentStopDate.checkYourAnswersLabel",
          value = ValueViewModel(answer.format(dateFormatter)),
          actions = Seq(
            ActionItemViewModel(
              "site.change",
              controllers.ceaseTrading.routes.SelfEmploymentStopDateController.onPageLoad(answers.id, CheckMode).url
            ).withVisuallyHiddenText(messages("ceaseTrading.selfEmploymentStopDate.change.hidden"))
              .withAttribute("id" -> "self-employment-stop")
          )
        )
    }
}
