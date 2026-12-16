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
import models.address.ConfirmedAddress
import models.cwf1.AddressType
import models.{CheckMode, UserAnswers}
import pages.{EnterUTRPage, QuestionPage}
import pages.cwf1.*
import play.api.i18n.Messages
import play.api.libs.json.Reads
import play.api.mvc.Call
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import viewmodels.checkAnswers.AddressJourneySummary
import viewmodels.govuk.all.SummaryListViewModel

/** The sections of Check your answers. Each one gives its rows, or the page of the first answer that is missing.
  *
  * A mandatory answer always counts as missing. An outstanding follow-up answer is listed as 'Enter information' so
  * that Check your answers can show it; it only counts as missing when `requireFollowUpAnswers` is set.
  */
object CheckYourAnswersSummary {

  /** Whether every answer has been given, so the form can be declared and submitted. */
  def isComplete(ua: UserAnswers)(implicit messages: Messages): Boolean =
    (
      for {
        _ <- agentDetailsRows(ua, requireFollowUpAnswers = true)
        _ <- personalDetailsRows(ua, requireFollowUpAnswers = true)
        _ <- businessDetailsRows(ua, requireFollowUpAnswers = true)
        _ <- businessActivityRows(ua, requireFollowUpAnswers = true)
      } yield ()
    ).isRight

  def agentDetailsRows(ua: UserAnswers, requireFollowUpAnswers: Boolean = false)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      areYouAnAgentRow <- whenAnswered(AreYouAnAgentPage, ua)(AreYouAnAgentSummary.row(ua))
                            .toRight(routes.AreYouAnAgentController.onPageLoad(ua.id, CheckMode))
      agentDetailsRows <- followUp(AgentDetailsPage, ua, requireFollowUpAnswers)(
                            AgentDetailsSummary.rows(ua).getOrElse(Seq.empty),
                            routes.AgentDetailsController.onPageLoad(ua.id, CheckMode)
                          )
      agentAddressRow  <- addressFollowUp(AgentAddressPage, AddressType.Agent, ua, requireFollowUpAnswers)
    } yield SummaryListViewModel(Seq(areYouAnAgentRow) ++ agentDetailsRows ++ agentAddressRow)

  def personalDetailsRows(ua: UserAnswers, requireFollowUpAnswers: Boolean = false)(implicit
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
      utrRow              <- followUp(EnterUTRPage, ua, requireFollowUpAnswers)(
                               EnterUTRSummary.row(ua),
                               routes.EnterUTRController.onPageLoad(ua.id, CheckMode)
                             )
      nameRow             <- NameSummary.row(ua).toRight(routes.NameController.onPageLoad(ua.id, CheckMode))
      hasPreviousNameRow  <- DoYouHaveAPreviousLastNameSummary
                               .row(ua)
                               .toRight(routes.DoYouHaveAPreviousLastNameController.onPageLoad(ua.id, CheckMode))
      previousNameRow     <- followUp(EnterPreviousLastNamePage, ua, requireFollowUpAnswers)(
                               EnterPreviousLastNameSummary.row(ua),
                               routes.EnterPreviousLastNameController.onPageLoad(ua.id, CheckMode)
                             )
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
      previousAddressRow  <-
        addressFollowUp(PreviousHomeAddressPage, AddressType.PreviousHome, ua, requireFollowUpAnswers)
      ukResidentRow       <- whenAnswered(AreYouUkResidentPage, ua)(AreYouUkResidentSummary.row(ua))
                               .toRight(routes.AreYouUkResidentController.onPageLoad(ua.id, CheckMode))
      nonEuCountryRow     <- followUp(HaveYouComeFromNonEuCountryPage, ua, requireFollowUpAnswers)(
                               HaveYouComeFromNonEuCountrySummary.row(ua),
                               routes.HaveYouComeFromNonEuCountryController.onPageLoad(ua.id, CheckMode)
                             )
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

  def businessDetailsRows(ua: UserAnswers, requireFollowUpAnswers: Boolean = false)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      hasBusinessNameRow   <- DoYouHaveABusinessNameSummary
                                .row(ua)
                                .toRight(routes.DoYouHaveABusinessNameController.onPageLoad(ua.id, CheckMode))
      businessNameRow      <- followUp(BusinessNamePage, ua, requireFollowUpAnswers)(
                                BusinessNameSummary.row(ua),
                                routes.BusinessNameController.onPageLoad(ua.id, CheckMode)
                              )
      sameAsHomeAddressRow <-
        IsBusinessAddressSameAsHomeAddressSummary
          .row(ua)
          .toRight(routes.IsBusinessAddressSameAsHomeAddressController.onPageLoad(ua.id, CheckMode))
      businessAddressRow   <- addressFollowUp(BusinessAddressPage, AddressType.Business, ua, requireFollowUpAnswers)
    } yield SummaryListViewModel(
      Seq(hasBusinessNameRow) ++ businessNameRow ++ Seq(sameAsHomeAddressRow) ++ businessAddressRow
    )

  def businessActivityRows(ua: UserAnswers, requireFollowUpAnswers: Boolean = false)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      selfEmployedWorkRow    <- SelfEmployedWorkSummary
                                  .row(ua)
                                  .toRight(routes.SelfEmployedWorkController.onPageLoad(ua.id, CheckMode))
      startDateRow           <- SelfEmploymentStartDateSummary
                                  .row(ua)
                                  .toRight(routes.SelfEmploymentStartDateController.onPageLoad(ua.id, CheckMode))
      businessActivitiesRow  <- whenAnswered(BusinessActivitiesPage, ua)(BusinessActivitiesSummary.row(ua))
                                  .toRight(routes.BusinessActivitiesController.onPageLoad(ua.id, CheckMode))
      workForAnotherRow      <-
        whenAnswered(DoYouWorkForAnotherPersonOrFirmPage, ua)(DoYouWorkForAnotherPersonOrFirmSummary.row(ua))
          .toRight(routes.DoYouWorkForAnotherPersonOrFirmController.onPageLoad(ua.id, CheckMode))
      personOrFirmNameRow    <- followUp(PersonOrFirmNamePage, ua, requireFollowUpAnswers)(
                                  PersonOrFirmNameSummary.row(ua),
                                  routes.PersonOrFirmNameController.onPageLoad(ua.id, CheckMode)
                                )
      personOrFirmAddressRow <-
        addressFollowUp(PersonOrFirmAddressPage, AddressType.PersonOrFirm, ua, requireFollowUpAnswers)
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

  // A follow-up summary only gives rows when its question applies, so rows without an answer mean it is outstanding.
  private def followUp[A: Reads](page: QuestionPage[A], ua: UserAnswers, requireAnswer: Boolean)(
    rows: Iterable[SummaryListRow],
    changeCall: => Call
  ): Either[Call, Seq[SummaryListRow]] =
    if (requireAnswer && rows.nonEmpty && ua.get(page).isEmpty) Left(changeCall) else Right(rows.toSeq)

  private def addressFollowUp(
    page: QuestionPage[ConfirmedAddress],
    addressType: AddressType,
    ua: UserAnswers,
    requireAnswer: Boolean
  )(implicit messages: Messages): Either[Call, Seq[SummaryListRow]] = {
    val row = AddressJourneySummary.row(ua, page)

    if (requireAnswer && row.isDefined && !ua.get(page).exists(_.address.isComplete))
      Left(routes.AddressLookupController.change(addressType, ua.id))
    else Right(row.toSeq)
  }
}
