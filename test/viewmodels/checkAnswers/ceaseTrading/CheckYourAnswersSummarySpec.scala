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

import base.SpecBase
import controllers.ceaseTrading.routes
import models.{CheckMode, ContactDetails}
import models.address.{AddressDetails, ConfirmedAddress, Country}
import models.ceaseTrading.{AddressType, AgentDetails, Name, WhyStopSelfEmployment}
import pages.{AgentAddressPage, EnterNiNumberPage, EnterUTRPage, HomeAddressPage, PreviousHomeAddressPage}
import pages.ceaseTrading.{AgentDetailsPage, AreYouAnAgentPage, ContactDetailsPage, DateOfBirthPage, DoYouHavePreviousNamePage, DoYouHaveUtrPage, EnterPreviousNamePage, MoveAddressPage, NamePage, SelfEmploymentStopDatePage, TradePage, WhyStopSelfEmploymentPage}
import play.api.i18n.Messages
import play.api.mvc.Call
import play.api.test.Helpers.stubMessages
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryList

import java.time.LocalDate

class CheckYourAnswersSummarySpec extends SpecBase {
  private given Messages = stubMessages()

  private val confirmedAddress: ConfirmedAddress = ConfirmedAddress(
    address = AddressDetails(
      lines = Seq("1 Main Street", "Flat 2"),
      town = Some("London"),
      postcode = Some("SW1A 1AA"),
      country = Some(Country("GB", "United Kingdom"))
    ),
    auditRef = "audit-ref-1"
  )

  private val incompleteAddress: ConfirmedAddress = confirmedAddress.copy(
    address = confirmedAddress.address.copy(postcode = None)
  )

  private val validDate = LocalDate.of(2024, 5, 10)

  private def recentMoveDate: LocalDate = LocalDate.now().minusYears(1)

  private val completeUserAnswers = emptyUserAnswers
    .set(AreYouAnAgentPage, true)
    .success
    .value
    .set(AgentDetailsPage, AgentDetails("Name Surname", Some("Reference")))
    .success
    .value
    .set(AgentAddressPage, confirmedAddress)
    .success
    .value
    .set(WhyStopSelfEmploymentPage, WhyStopSelfEmployment.NeverBeenSelfEmployed)
    .success
    .value
    .set(SelfEmploymentStopDatePage, validDate)
    .success
    .value
    .set(TradePage, "Trade")
    .success
    .value
    .set(EnterNiNumberPage, "Nino")
    .success
    .value
    .set(DoYouHaveUtrPage, true)
    .success
    .value
    .set(EnterUTRPage, "UTR")
    .success
    .value
    .set(NamePage, Name("Name", "Surname"))
    .success
    .value
    .set(DoYouHavePreviousNamePage, true)
    .success
    .value
    .set(EnterPreviousNamePage, "Previous Name")
    .success
    .value
    .set(DateOfBirthPage, validDate)
    .success
    .value
    .set(HomeAddressPage, confirmedAddress)
    .success
    .value
    .set(MoveAddressPage, recentMoveDate)
    .success
    .value
    .set(PreviousHomeAddressPage, confirmedAddress)
    .success
    .value
    .set(ContactDetailsPage, ContactDetails("email", "phone number"))
    .success
    .value

  private def rowCount(result: Either[Call, SummaryList]): Either[Call, Int] = result.map(_.rows.size)

  "CheckYourAnswersSummary" - {
    "agentDetailsRows" - {
      "show only the agent question, without redirecting, when it is unanswered" in {
        val userAnswers = completeUserAnswers.remove(AreYouAnAgentPage).success.value

        rowCount(CheckYourAnswersSummary.agentDetailsRows(userAnswers)) mustBe Right(1)
      }

      "not require agent details when the user is not an agent" in {
        val userAnswers = completeUserAnswers
          .set(AreYouAnAgentPage, false)
          .success
          .value
          .remove(AgentDetailsPage)
          .success
          .value
          .remove(AgentAddressPage)
          .success
          .value

        CheckYourAnswersSummary.agentDetailsRows(userAnswers).map(_.rows.size) mustBe Right(1)
      }

      "still show the agent details rows when the user is an agent and details are missing" in {
        val userAnswers = completeUserAnswers.remove(AgentDetailsPage).success.value

        rowCount(CheckYourAnswersSummary.agentDetailsRows(userAnswers)) mustBe
          rowCount(CheckYourAnswersSummary.agentDetailsRows(completeUserAnswers))
      }

      "return a summary when all required agent details are complete" in {
        CheckYourAnswersSummary
          .agentDetailsRows(
            completeUserAnswers
          )
          .isRight mustBe true
      }

      "not redirect when the agent address is incomplete" in {
        val userAnswers = completeUserAnswers.set(AgentAddressPage, incompleteAddress).success.value

        CheckYourAnswersSummary.agentDetailsRows(userAnswers).isRight mustBe true
      }

      "still show the agent address row when the agent address is missing" in {
        val userAnswers = completeUserAnswers.remove(AgentAddressPage).success.value

        rowCount(CheckYourAnswersSummary.agentDetailsRows(userAnswers)) mustBe
          rowCount(CheckYourAnswersSummary.agentDetailsRows(completeUserAnswers))
      }
    }

    "stoppingSelfAssessmentRows" - {
      "redirect to WhyStopSelfEmployment when unanswered" in {
        val userAnswers = completeUserAnswers.remove(WhyStopSelfEmploymentPage).success.value

        CheckYourAnswersSummary.stoppingSelfAssessmentRows(userAnswers) mustBe Left(
          routes.WhyStopSelfEmploymentController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "redirect to SelfEmploymentStopDate when unanswered" in {
        val userAnswers = completeUserAnswers.remove(SelfEmploymentStopDatePage).success.value

        CheckYourAnswersSummary.stoppingSelfAssessmentRows(userAnswers) mustBe Left(
          routes.SelfEmploymentStopDateController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "redirect to Trade when unanswered" in {
        val userAnswers = completeUserAnswers.remove(TradePage).success.value

        CheckYourAnswersSummary.stoppingSelfAssessmentRows(userAnswers) mustBe Left(
          routes.TradeController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "return a summary when all stopping self-assessment answers are complete" in {
        CheckYourAnswersSummary.stoppingSelfAssessmentRows(completeUserAnswers).isRight mustBe true
      }
    }

    "personalInformationRows" - {
      "redirect to EnterNiNumber when unanswered" in {
        val userAnswers = completeUserAnswers.remove(EnterNiNumberPage).success.value

        CheckYourAnswersSummary.personalInformationRows(userAnswers) mustBe Left(
          routes.EnterNiNumberController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "show DoYouHaveUtr and hide EnterUTR, without redirecting, when DoYouHaveUtr is unanswered" in {
        val unanswered = completeUserAnswers.remove(DoYouHaveUtrPage).success.value
        val answeredNo = completeUserAnswers.set(DoYouHaveUtrPage, false).success.value

        CheckYourAnswersSummary.personalInformationRows(unanswered).isRight mustBe true
        rowCount(CheckYourAnswersSummary.personalInformationRows(unanswered)) mustBe
          rowCount(CheckYourAnswersSummary.personalInformationRows(answeredNo))
      }

      "still show the EnterUTR row when the user has a UTR but has not entered it" in {
        val userAnswers = completeUserAnswers.remove(EnterUTRPage).success.value

        rowCount(CheckYourAnswersSummary.personalInformationRows(userAnswers)) mustBe
          rowCount(CheckYourAnswersSummary.personalInformationRows(completeUserAnswers))
      }

      "not require EnterUTR when the user does not have a UTR" in {
        val userAnswers = completeUserAnswers
          .set(DoYouHaveUtrPage, false)
          .success
          .value
          .remove(EnterUTRPage)
          .success
          .value

        CheckYourAnswersSummary.personalInformationRows(userAnswers).isRight mustBe true
      }

      "redirect to Name when unanswered" in {
        val userAnswers = completeUserAnswers.remove(NamePage).success.value

        CheckYourAnswersSummary.personalInformationRows(userAnswers) mustBe Left(
          routes.NameController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "show DoYouHavePreviousName and hide EnterPreviousName, without redirecting, when DoYouHavePreviousName is unanswered" in {
        val unanswered = completeUserAnswers.remove(DoYouHavePreviousNamePage).success.value
        val answeredNo = completeUserAnswers.set(DoYouHavePreviousNamePage, false).success.value

        CheckYourAnswersSummary.personalInformationRows(unanswered).isRight mustBe true
        rowCount(CheckYourAnswersSummary.personalInformationRows(unanswered)) mustBe
          rowCount(CheckYourAnswersSummary.personalInformationRows(answeredNo))
      }

      "still show the EnterPreviousName row when the user has a previous name but has not entered it" in {
        val userAnswers = completeUserAnswers.remove(EnterPreviousNamePage).success.value

        rowCount(CheckYourAnswersSummary.personalInformationRows(userAnswers)) mustBe
          rowCount(CheckYourAnswersSummary.personalInformationRows(completeUserAnswers))
      }

      "not require EnterPreviousName when the user does not have a previous name" in {
        val userAnswers = completeUserAnswers
          .set(DoYouHavePreviousNamePage, false)
          .success
          .value
          .remove(EnterPreviousNamePage)
          .success
          .value

        CheckYourAnswersSummary.personalInformationRows(userAnswers).isRight mustBe true
      }

      "redirect to the home address journey when the home address is missing or incomplete" in {
        Seq(
          completeUserAnswers.remove(HomeAddressPage).success.value,
          completeUserAnswers.set(HomeAddressPage, incompleteAddress).success.value
        ).foreach { userAnswers =>
          CheckYourAnswersSummary.personalInformationRows(userAnswers) mustBe Left(
            routes.AddressLookupController.change(AddressType.Home, userAnswers.id)
          )
        }
      }

      "redirect to DateOfBirth when unanswered" in {
        val userAnswers = completeUserAnswers.remove(DateOfBirthPage).success.value

        CheckYourAnswersSummary.personalInformationRows(userAnswers) mustBe Left(
          routes.DateOfBirthController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "redirect to MoveAddress when unanswered" in {
        val userAnswers = completeUserAnswers.remove(MoveAddressPage).success.value

        CheckYourAnswersSummary.personalInformationRows(userAnswers) mustBe Left(
          routes.MoveAddressController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "not redirect when the previous home address is incomplete" in {
        val userAnswers = completeUserAnswers.set(PreviousHomeAddressPage, incompleteAddress).success.value

        CheckYourAnswersSummary.personalInformationRows(userAnswers).isRight mustBe true
      }

      "still show the previous home address row when it is missing and the user moved exactly 3 years ago" in {
        val userAnswers = completeUserAnswers
          .set(MoveAddressPage, LocalDate.now().minusYears(3))
          .success
          .value
          .remove(PreviousHomeAddressPage)
          .success
          .value

        rowCount(CheckYourAnswersSummary.personalInformationRows(userAnswers)) mustBe
          rowCount(CheckYourAnswersSummary.personalInformationRows(completeUserAnswers))
      }

      "not require a previous home address when the user moved more than 3 years ago" in {
        val userAnswers = completeUserAnswers
          .set(MoveAddressPage, LocalDate.now().minusYears(3).minusDays(1))
          .success
          .value
          .remove(PreviousHomeAddressPage)
          .success
          .value

        CheckYourAnswersSummary.personalInformationRows(userAnswers).isRight mustBe true
      }

      "hide saved follow-up answers that no longer apply" in {
        val allRows = CheckYourAnswersSummary.personalInformationRows(completeUserAnswers).map(_.rows.size).getOrElse(0)

        Seq(
          completeUserAnswers.set(DoYouHaveUtrPage, false).success.value,
          completeUserAnswers.set(DoYouHavePreviousNamePage, false).success.value,
          completeUserAnswers.set(MoveAddressPage, LocalDate.now().minusYears(3).minusDays(1)).success.value
        ).foreach { userAnswers =>
          val result = CheckYourAnswersSummary.personalInformationRows(userAnswers)

          result.isRight mustBe true
          result.map(_.rows.size).getOrElse(0) must be < allRows
        }
      }

      "redirect to ContactDetails when unanswered" in {
        val userAnswers = completeUserAnswers.remove(ContactDetailsPage).success.value

        CheckYourAnswersSummary.personalInformationRows(userAnswers) mustBe Left(
          routes.ContactDetailsController.onPageLoad(userAnswers.id, CheckMode)
        )
      }

      "return a summary when all required personal information is complete" in {
        CheckYourAnswersSummary.personalInformationRows(completeUserAnswers).isRight mustBe true
      }
    }

//    "isComplete" - {
//      "return true when every section is complete" in {
//        CheckYourAnswersSummary.isComplete(completeUserAnswers) mustBe true
//      }
//
//      "return true when the user is not an agent and has no agent answers" in {
//        val userAnswers = completeUserAnswers
//          .set(AreYouAnAgentPage, false)
//          .success
//          .value
//          .remove(AgentDetailsPage)
//          .success
//          .value
//          .remove(AgentAddressPage)
//          .success
//          .value
//
//        CheckYourAnswersSummary.isComplete(userAnswers) mustBe true
//      }
//
//      "return true when only optional answers are missing" in {
//        val userAnswers = completeUserAnswers
//          .remove(AgentDetailsPage)
//          .success
//          .value
//          .remove(AgentAddressPage)
//          .success
//          .value
//          .remove(EnterUTRPage)
//          .success
//          .value
//          .remove(EnterPreviousNamePage)
//          .success
//          .value
//          .remove(PreviousHomeAddressPage)
//          .success
//          .value
//
//        CheckYourAnswersSummary.isComplete(userAnswers) mustBe true
//      }
//
//      "return false when any mandatory answer is missing" in {
//        Seq(
//          completeUserAnswers.remove(WhyStopSelfEmploymentPage).success.value,
//          completeUserAnswers.remove(SelfEmploymentStopDatePage).success.value,
//          completeUserAnswers.remove(TradePage).success.value,
//          completeUserAnswers.remove(EnterNiNumberPage).success.value,
//          completeUserAnswers.remove(NamePage).success.value,
//          completeUserAnswers.remove(DateOfBirthPage).success.value,
//          completeUserAnswers.remove(HomeAddressPage).success.value,
//          completeUserAnswers.remove(MoveAddressPage).success.value,
//          completeUserAnswers.remove(ContactDetailsPage).success.value
//        ).foreach { userAnswers =>
//          CheckYourAnswersSummary.isComplete(userAnswers) mustBe false
//        }
//      }
//    }
  }
}
