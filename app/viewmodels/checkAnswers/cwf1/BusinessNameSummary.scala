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

package viewmodels.checkAnswers.cwf1

import models.{CheckMode, UserAnswers}
import pages.cwf1.{BusinessNamePage, DoYouHaveABusinessNamePage}
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.HtmlContent
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object BusinessNameSummary {

  def row(answers: UserAnswers)(implicit messages: Messages): Option[SummaryListRow] = {
    val maybeAnswer = answers.get(BusinessNamePage)

    val businessHasName = answers.get(DoYouHaveABusinessNamePage)

    businessHasName match {
      case Some(true) =>
        Some(
          SummaryListRowViewModel(
            key = "cwf1.businessName.checkYourAnswersLabel",
            value = maybeAnswer.fold(
              ValueViewModel(
                HtmlContent(
                  s"""<a class="govuk-link"
                       |href="${controllers.cwf1.routes.BusinessNameController.onPageLoad(answers.id, CheckMode).url}">
                       |${messages("site.enterInformation")}
                       |</a>""".stripMargin
                )
              )
            )(businessName => ValueViewModel(Text(businessName))),
            actions =
              if (maybeAnswer.nonEmpty)
                Seq(
                  ActionItemViewModel(
                    "site.change",
                    controllers.cwf1.routes.BusinessNameController.onPageLoad(answers.id, CheckMode).url
                  )
                    .withVisuallyHiddenText(messages("cwf1.businessName.change.hidden"))
                    .withAttribute("id" -> "business-name")
                )
              else Nil
          )
        )
      case _          =>
        None
    }
  }
}
