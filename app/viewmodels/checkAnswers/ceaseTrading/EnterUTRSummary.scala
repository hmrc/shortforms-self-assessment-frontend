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
import pages.EnterUTRPage
import pages.ceaseTrading.DoYouHaveUtrPage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.{HtmlContent, Text}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object EnterUTRSummary {

  def row(answers: UserAnswers)(implicit messages: Messages): Option[Seq[SummaryListRow]] = {
    val maybeAnswer = answers.get(EnterUTRPage)

    val doYouHaveUtrPage = answers.get(DoYouHaveUtrPage)

    doYouHaveUtrPage match {
      case Some(true)  =>
        Some(
          Seq(
            SummaryListRowViewModel(
              key = "ceaseTrading.enterUTR.checkYourAnswersLabel",
              value = maybeAnswer.fold(
                ValueViewModel(
                  HtmlContent(
                    s"""<a class="govuk-link"
                     |href="${controllers.ceaseTrading.routes.EnterUTRController
                        .onPageLoad(answers.id, CheckMode)
                        .url}">
                     |${messages("site.enterInformation")}
                     |</a>""".stripMargin
                  )
                )
              )(utr => ValueViewModel(Text(utr))),
              actions =
                if (maybeAnswer.nonEmpty)
                  Seq(
                    ActionItemViewModel(
                      "site.change",
                      controllers.ceaseTrading.routes.EnterUTRController.onPageLoad(answers.id, CheckMode).url
                    )
                      .withVisuallyHiddenText(messages("ceaseTrading.enterUTR.change.hidden"))
                      .withAttribute("id" -> "unique-taxpayer-reference")
                  )
                else Nil
            )
          )
        )
      case Some(false) => Some(Seq.empty)
      case _           => None
    }
  }
}
