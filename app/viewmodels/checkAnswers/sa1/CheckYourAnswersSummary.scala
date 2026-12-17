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

import controllers.sa1.routes
import models.{CheckMode, UserAnswers}
import pages.sa1.*
import play.api.i18n.Messages
import play.api.mvc.Call
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryList
import viewmodels.checkAnswers.AddressJourneySummary
import viewmodels.govuk.summarylist.SummaryListViewModel

object CheckYourAnswersSummary {

  def isComplete(answers: UserAnswers)(implicit messages: Messages): Boolean =
    (
      for {
        _ <- personalDetailsRows(answers, requireFollowUpAnswers = true)
        _ <- applicationDetailsRows(answers, requireFollowUpAnswers = true)
      } yield ()
    ).isRight

  def personalDetailsRows(answers: UserAnswers, requireFollowUpAnswers: Boolean = false)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      nameRows            <- NameSummary
                               .rows(answers)
                               .toRight(routes.NameController.onPageLoad(answers.id, CheckMode))
      previousLastNameRow <-
        AddPreviousLastNameSummary
          .row(answers)
          .toRight(routes.AddPreviousLastNameController.onPageLoad(answers.id, CheckMode))
      _                   <- missingPreviousNameCall(answers, requireFollowUpAnswers).toLeft(())
      dateOfBirthRow      <- DateOfBirthSummary
                               .row(answers)
                               .toRight(routes.DateOfBirthController.onPageLoad(answers.id, CheckMode))
      contactDetailsRows  <-
        ContactDetailsSummary
          .rows(answers)
          .toRight(routes.ContactDetailsController.onPageLoad(answers.id, CheckMode))
      addressRow          <- AddressJourneySummary
                               .row(answers, pages.AddressPage)
                               .toRight(routes.AddressLookupController.change(answers.id))
      moveAddressRow      <- MoveAddressSummary
                               .row(answers)
                               .toRight(routes.MoveAddressController.onPageLoad(answers.id, CheckMode))
      doYouHaveNinoRow    <- DoYouHaveANinoSummary
                               .row(answers)
                               .toRight(routes.DoYouHaveANinoController.onPageLoad(answers.id, CheckMode))
      _                   <- missingNinoFollowUpCall(answers, requireFollowUpAnswers).toLeft(())
    } yield SummaryListViewModel(
      nameRows ++
        Seq(previousLastNameRow) ++
        EnterPreviousLastNameSummary.rows(answers) ++
        Seq(dateOfBirthRow, addressRow, moveAddressRow) ++
        contactDetailsRows ++
        Seq(doYouHaveNinoRow) ++
        EnterNationalInsuranceNumberSummary.row(answers) ++
        NoNinoReasonSummary.row(answers)
    )

  def applicationDetailsRows(answers: UserAnswers, requireFollowUpAnswers: Boolean = false)(implicit
    messages: Messages
  ): Either[Call, SummaryList] =
    for {
      rows           <- WhyTaxReturnSummary
                          .rows(answers)
                          .toRight(routes.WhyTaxReturnController.onPageLoad(answers.id, CheckMode))
      missingDateCall = if (requireFollowUpAnswers) WhyTaxReturnSummary.firstMissingDateCall(answers) else None
      _              <- missingDateCall.toLeft(())
    } yield SummaryListViewModel(rows)

  private def missingPreviousNameCall(answers: UserAnswers, requireAnswer: Boolean): Option[Call] =
    Option.when(
      requireAnswer &&
        answers.get(AddPreviousLastNamePage).contains(true) &&
        answers.get(PreviousLastNamePage).isEmpty
    )(routes.EnterPreviousLastNameController.onPageLoad(answers.id, CheckMode))

  private def missingNinoFollowUpCall(answers: UserAnswers, requireAnswer: Boolean): Option[Call] =
    if (!requireAnswer) None
    else
      answers.get(DoYouHaveANinoPage) match {
        case Some(true) if answers.get(EnterNationalInsuranceNumberPage).isEmpty =>
          Some(routes.EnterNationalInsuranceNumberController.onPageLoad(answers.id, CheckMode))
        case Some(false) if answers.get(NoNinoReasonPage).isEmpty                =>
          Some(routes.NoNinoReasonController.onPageLoad(answers.id, CheckMode))
        case _                                                                   => None
      }
}
