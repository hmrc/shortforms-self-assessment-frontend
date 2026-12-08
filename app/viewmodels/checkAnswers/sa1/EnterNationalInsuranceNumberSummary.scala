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

import models.{CheckMode, UserAnswers}
import pages.sa1.{DoYouHaveANinoPage, EnterNationalInsuranceNumberPage}
import play.api.i18n.Messages
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.govukfrontend.views.Aliases.HtmlContent
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object EnterNationalInsuranceNumberSummary {

  def row(answers: UserAnswers)(implicit messages: Messages): Seq[SummaryListRow] =
    answers.get(DoYouHaveANinoPage) match {
      case Some(true) =>
        val nino       = answers.get(EnterNationalInsuranceNumberPage)
        val isProvided = nino.isDefined

        Seq(
          SummaryListRowViewModel(
            key = "sa1.enterNationalInsuranceNumber.checkYourAnswersLabel",
            value = nino.fold(
              ValueViewModel(
                HtmlContent(
                  s"""<a class="govuk-link"
                     |href="${controllers.sa1.routes.EnterNationalInsuranceNumberController
                      .onPageLoad(answers.id, CheckMode)
                      .url}">
                     |${messages("site.enterInformation")}
                     |</a>""".stripMargin
                )
              )
            )(nino =>
              ValueViewModel(
                HtmlFormat.escape(nino).toString
              )
            ),
            actions =
              if (isProvided)
                Seq(
                  ActionItemViewModel(
                    "site.change",
                    controllers.sa1.routes.EnterNationalInsuranceNumberController.onPageLoad(answers.id, CheckMode).url
                  ).withVisuallyHiddenText(
                    messages("sa1.enterNationalInsuranceNumber.change.hidden")
                  ).withAttribute("id" -> "national-insurance-number")
                )
              else Nil
          )
        )
      case _          => Seq.empty
    }
}
