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

package controllers.cwf1

import controllers.{AppController, AppControllerComponents}
import models.UserAnswers
import pages.cwf1.*
import play.api.i18n.Messages
import play.api.mvc.{Action, AnyContent}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.checkAnswers.AddressJourneySummary
import viewmodels.checkAnswers.cwf1.*
import viewmodels.govuk.all.SummaryListViewModel
import views.html.cwf1.CheckYourAnswersView

import javax.inject.Inject

class CheckYourAnswersController @Inject() (
  val controllerComponents: AppControllerComponents,
  view: CheckYourAnswersView
) extends AppController {

  def onPageLoad(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId) { implicit request =>

    val agentDetailsSummary =
      SummaryListViewModel(rows = agentDetailsRows(request.userAnswers))

    val personalDetailsSummary =
      SummaryListViewModel(rows = personalDetailsRows(request.userAnswers))

    val businessDetailsSummary =
      SummaryListViewModel(rows = businessDetailsRows(request.userAnswers))

    val businessActivitySummary =
      SummaryListViewModel(rows = businessActivityRows(request.userAnswers))

    Ok(
      view(
        journeyId,
        agentDetailsSummary,
        personalDetailsSummary,
        businessDetailsSummary,
        businessActivitySummary
      )
    )
  }

  def onSubmit(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId) { implicit request =>
    // TODO: Redirect to Declaration page
    Redirect(controllers.sa1.routes.DeclarationController.onPageLoad(journeyId))
  }

  private def agentDetailsRows(ua: UserAnswers)(implicit messages: Messages) =
    AreYouAnAgentSummary.row(ua).toSeq ++
      AgentDetailsSummary.rows(ua).getOrElse(Seq.empty) ++
      AddressJourneySummary.row(ua, AgentAddressPage).toSeq

  private def personalDetailsRows(ua: UserAnswers)(implicit messages: Messages): Seq[SummaryListRow] =
    EnterNiNumberSummary.row(ua).toSeq ++
      HaveYouRegisteredForSelfAssessmentSummary.row(ua).toSeq ++
      EnterUTRSummary.row(ua).toSeq ++
      NameSummary.rows(ua).getOrElse(Seq.empty) ++
      DoYouHaveAPreviousLastNameSummary.row(ua).toSeq ++
      EnterPreviousLastNameSummary.row(ua).toSeq ++
      DateOfBirthSummary.row(ua).toSeq ++
      ContactDetailsSummary.rows(ua).getOrElse(Seq.empty) ++
      AddressJourneySummary.row(ua, HomeAddressPage).toSeq ++
      MoveAddressSummary.row(ua).toSeq ++
      AddressJourneySummary.row(ua, PreviousHomeAddressPage).toSeq ++
      AreYouUkResidentSummary.row(ua).toSeq ++
      HaveYouComeFromNonEuCountrySummary.row(ua).toSeq

  private def businessDetailsRows(ua: UserAnswers)(implicit messages: Messages): Seq[SummaryListRow] =
    DoYouHaveABusinessNameSummary.row(ua).toSeq ++
      // TODO: BUSINESS NAME PAGE DTR-9540
      // TODO: business address same as home address DTR-9536
      AddressJourneySummary.row(ua, BusinessAddressPage).toSeq

  private def businessActivityRows(ua: UserAnswers)(implicit messages: Messages): Seq[SummaryListRow] =
    SelfEmployedWorkSummary.row(ua).toSeq ++
      SelfEmploymentStartDateSummary.row(ua).toSeq ++
      BusinessActivitiesSummary.row(ua).toSeq ++
      // TODO: Do you work for another person or firm? DTR-9728
      // TODO: Person or firm name DTR-9733
      AddressJourneySummary.row(ua, PersonOrFirmAddressPage).toSeq
}
