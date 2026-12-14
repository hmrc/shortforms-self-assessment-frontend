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
import pages.ceaseTrading.NamePage
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*
import viewmodels.implicits.*

object NameSummary {

  def row(answers: UserAnswers)(implicit messages: Messages): Option[SummaryListRow] =
    answers.get(NamePage).map { name =>
      SummaryListRowViewModel(
        key = "ceaseTrading.name.checkYourAnswersLabel",
        value = ValueViewModel(
          Text(s"${name.firstName} ${name.lastName}")
        ),
        actions = Seq(
          ActionItemViewModel(
            "site.change",
            controllers.ceaseTrading.routes.NameController.onPageLoad(answers.id, CheckMode).url
          ).withVisuallyHiddenText(messages("ceaseTrading.name.change.hidden"))
            .withAttribute("id" -> "name")
        )
      )
    }
}
