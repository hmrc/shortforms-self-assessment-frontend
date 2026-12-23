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

import controllers.cwf1.routes
import models.cwf1.AddressType
import models.{CheckMode, UserAnswers}
import pages.{AgentAddressPage, BusinessAddressPage, HomeAddressPage, PersonOrFirmAddressPage, PreviousHomeAddressPage, QuestionPage}
import pages.cwf1.*
import play.api.i18n.Messages
import play.api.libs.json.Reads
import play.api.mvc.Call
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import viewmodels.checkAnswers.AddressJourneySummary
import viewmodels.govuk.all.SummaryListViewModel

/** The sections of Check your answers. Each one gives its rows, or the page of the first answer that is missing.
  *
  * A mandatory answer always counts as missing. An outstanding follow-up answer is listed as 'Enter information'.
  */
object CheckYourAnswersSummary {

  def agentDetailsRows(ua: UserAnswers)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      areYouAnAgentRow <- whenAnswered(AreYouAnAgentPage, ua)(AreYouAnAgentSummary.row(ua))
                            .toRight(routes.AreYouAnAgentController.onPageLoad(ua.id, CheckMode))
      agentDetailsRows  = AgentDetailsSummary.rows(ua).getOrElse(Seq.empty)
      agentAddressRow   = AddressJourneySummary.row(ua, AgentAddressPage)
    } yield SummaryListViewModel(Seq(areYouAnAgentRow) ++ agentDetailsRows ++ agentAddressRow)

  def personalDetailsRows(ua: UserAnswers)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      niNumberRow         <- EnterNiNumberSummary
                               .row(ua)
                               .toRight(routes.EnterNiNumberController.onPageLoad(ua.id, CheckMode))
      registeredBeforeRow <-
        HaveYouRegisteredForSelfAssessmentSummary
          .row(ua)
          .toRight(routes.HaveYouRegisteredForSelfAssessmentController.onPageLoad(ua.id, CheckMode))
      utrRow               = EnterUTRSummary.row(ua)
      nameRow             <- NameSummary.row(ua).toRight(routes.NameController.onPageLoad(ua.id, CheckMode))
      hasPreviousNameRow  <- DoYouHaveAPreviousLastNameSummary
                               .row(ua)
                               .toRight(routes.DoYouHaveAPreviousLastNameController.onPageLoad(ua.id, CheckMode))
      previousNameRow      = EnterPreviousLastNameSummary.row(ua)
      dateOfBirthRow      <- DateOfBirthSummary
                               .row(ua)
                               .toRight(routes.DateOfBirthController.onPageLoad(ua.id, CheckMode))
      contactDetailsRows  <- ContactDetailsSummary
                               .rows(ua)
                               .toRight(routes.ContactDetailsController.onPageLoad(ua.id, CheckMode))
      homeAddressRow      <- AddressJourneySummary
                               .row(ua, HomeAddressPage)
                               .toRight(routes.AddressLookupController.change(AddressType.Home, ua.id))
      moveAddressRow      <- MoveAddressSummary
                               .row(ua)
                               .toRight(routes.MoveAddressController.onPageLoad(ua.id, CheckMode))
      previousAddressRow   = AddressJourneySummary.row(ua, PreviousHomeAddressPage)
      ukResidentRow       <- whenAnswered(AreYouUkResidentPage, ua)(AreYouUkResidentSummary.row(ua))
                               .toRight(routes.AreYouUkResidentController.onPageLoad(ua.id, CheckMode))
      nonEuCountryRow      = HaveYouComeFromNonEuCountrySummary.row(ua)
    } yield SummaryListViewModel(
      Seq(niNumberRow, registeredBeforeRow) ++
        utrRow ++
        Seq(nameRow, hasPreviousNameRow) ++
        previousNameRow ++
        Seq(dateOfBirthRow) ++
        contactDetailsRows ++
        Seq(homeAddressRow, moveAddressRow) ++
        previousAddressRow ++
        Seq(ukResidentRow) ++
        nonEuCountryRow
    )

  def businessDetailsRows(ua: UserAnswers)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      hasBusinessNameRow   <- DoYouHaveABusinessNameSummary
                                .row(ua)
                                .toRight(routes.DoYouHaveABusinessNameController.onPageLoad(ua.id, CheckMode))
      businessNameRow       = BusinessNameSummary.row(ua)
      sameAsHomeAddressRow <-
        IsBusinessAddressSameAsHomeAddressSummary
          .row(ua)
          .toRight(routes.IsBusinessAddressSameAsHomeAddressController.onPageLoad(ua.id, CheckMode))
      businessAddressRow    = AddressJourneySummary.row(ua, BusinessAddressPage)
    } yield SummaryListViewModel(
      Seq(hasBusinessNameRow) ++ businessNameRow ++ Seq(sameAsHomeAddressRow) ++ businessAddressRow
    )

  def businessActivityRows(ua: UserAnswers)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      selfEmployedWorkRow   <- SelfEmployedWorkSummary
                                 .row(ua)
                                 .toRight(routes.SelfEmployedWorkController.onPageLoad(ua.id, CheckMode))
      startDateRow          <- SelfEmploymentStartDateSummary
                                 .row(ua)
                                 .toRight(routes.SelfEmploymentStartDateController.onPageLoad(ua.id, CheckMode))
      businessActivitiesRow <- whenAnswered(BusinessActivitiesPage, ua)(BusinessActivitiesSummary.row(ua))
                                 .toRight(routes.BusinessActivitiesController.onPageLoad(ua.id, CheckMode))
      workForAnotherRow     <-
        whenAnswered(DoYouWorkForAnotherPersonOrFirmPage, ua)(DoYouWorkForAnotherPersonOrFirmSummary.row(ua))
          .toRight(routes.DoYouWorkForAnotherPersonOrFirmController.onPageLoad(ua.id, CheckMode))
      personOrFirmNameRow    = PersonOrFirmNameSummary.row(ua)
      personOrFirmAddressRow = AddressJourneySummary.row(ua, PersonOrFirmAddressPage)
    } yield SummaryListViewModel(
      Seq(selfEmployedWorkRow, startDateRow, businessActivitiesRow, workForAnotherRow) ++
        personOrFirmNameRow ++
        personOrFirmAddressRow
    )

  // These summaries show an 'Enter information' row when the question is unanswered, so check the answer itself.
  private def whenAnswered[A: Reads](page: QuestionPage[A], ua: UserAnswers)(
    row: Option[SummaryListRow]
  ): Option[SummaryListRow] =
    row.filter(_ => ua.get(page).isDefined)

}
