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

import base.{Cwf1UserAnswersFixtures, SpecBase}
import models.{CheckMode, UserAnswers}
import models.address.{AddressDetails, ConfirmedAddress}
import models.cwf1.AgentDetails
import org.scalatest.EitherValues
import org.scalatest.prop.TableDrivenPropertyChecks
import pages.cwf1.*
import pages.{EnterNiNumberPage, EnterUTRPage, Page}
import play.api.i18n.Messages
import play.api.test.Helpers.stubMessages

import java.time.LocalDate

class CheckYourAnswersSummarySpec extends SpecBase with TableDrivenPropertyChecks with EitherValues {

  private given Messages = stubMessages()

  private val complete: UserAnswers = Cwf1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)
  private val address               = Cwf1UserAnswersFixtures.confirmedAddress

  private type Change = UserAnswers => UserAnswers

  "isComplete" - {

    "must be true when every question is answered and no follow-up question applies" in {
      CheckYourAnswersSummary.isComplete(complete) mustBe true
    }

    "must be false when a mandatory answer is missing" in {
      val withoutMandatoryAnswer = Table[UserAnswers](
        "answers",
        complete.delete(AreYouAnAgentPage),
        complete.delete(EnterNiNumberPage),
        complete.delete(HaveYouRegisteredForSelfAssessmentPage),
        complete.delete(NamePage),
        complete.delete(DoYouHaveAPreviousLastNamePage),
        complete.delete(DateOfBirthPage),
        complete.delete(ContactDetailsPage),
        complete.delete(HomeAddressPage),
        complete.delete(MoveAddressPage),
        complete.delete(AreYouUkResidentPage),
        complete.delete(DoYouHaveABusinessNamePage),
        complete.delete(SelfEmployedWorkPage),
        complete.delete(SelfEmploymentStartDatePage),
        complete.delete(BusinessActivitiesPage),
        complete.delete(IsBusinessAddressSameAsHomeAddressPage),
        complete.delete(DoYouWorkForAnotherPersonOrFirmPage)
      )

      forAll(withoutMandatoryAnswer) { answers =>
        CheckYourAnswersSummary.isComplete(answers) mustBe false
      }
    }

    "must need each follow-up answer once its screener question asks for it" in {
      val followUps = Table[Page, Change, Seq[Change]](
        ("follow-up", "screener answer", "follow-up answers, each still needed until the last"),
        (
          AgentDetailsPage,
          _.update(AreYouAnAgentPage, true),
          Seq(_.update(AgentDetailsPage, AgentDetails("Agent Smith", None)), _.update(AgentAddressPage, address))
        ),
        (
          EnterUTRPage,
          _.update(HaveYouRegisteredForSelfAssessmentPage, true),
          Seq(_.update(EnterUTRPage, "1234567890"))
        ),
        (
          EnterPreviousLastNamePage,
          _.update(DoYouHaveAPreviousLastNamePage, true),
          Seq(_.update(EnterPreviousLastNamePage, "Smith"))
        ),
        (
          PreviousHomeAddressPage,
          _.update(MoveAddressPage, LocalDate.now().minusYears(1)),
          Seq(_.update(PreviousHomeAddressPage, address))
        ),
        (
          HaveYouComeFromNonEuCountryPage,
          _.update(AreYouUkResidentPage, false),
          Seq(_.update(HaveYouComeFromNonEuCountryPage, true))
        ),
        (BusinessNamePage, _.update(DoYouHaveABusinessNamePage, true), Seq(_.update(BusinessNamePage, "ACME"))),
        (
          BusinessAddressPage,
          _.update(IsBusinessAddressSameAsHomeAddressPage, false),
          Seq(_.update(BusinessAddressPage, address))
        ),
        (
          PersonOrFirmNamePage,
          _.update(DoYouWorkForAnotherPersonOrFirmPage, true),
          Seq(_.update(PersonOrFirmNamePage, "A Firm"), _.update(PersonOrFirmAddressPage, address))
        )
      )

      forAll(followUps) { (followUp, answerScreener, followUpAnswers) =>
        withClue(s"$followUp: ") {
          val finished = followUpAnswers.foldLeft(answerScreener(complete)) { (answers, answerFollowUp) =>
            CheckYourAnswersSummary.isComplete(answers) mustBe false
            answerFollowUp(answers)
          }

          CheckYourAnswersSummary.isComplete(finished) mustBe true
        }
      }
    }

    "must not need a previous address when the user moved more than three years ago" in {
      val movedLongAgo = complete.update(MoveAddressPage, LocalDate.now().minusYears(3).minusDays(1))

      CheckYourAnswersSummary.isComplete(movedLongAgo) mustBe true
    }

    "must treat an address without two lines and a postcode as missing" in {
      val incompleteAddresses = Table(
        "address",
        AddressDetails(Seq("1 Main Street"), postcode = Some("SW1A 1AA")),
        AddressDetails(Seq("1 Main Street", "Flat 2"), postcode = None),
        AddressDetails(Seq("1 Main Street", "Flat 2"), postcode = Some("  "))
      )

      forAll(incompleteAddresses) { incomplete =>
        val answers = complete.update(HomeAddressPage, ConfirmedAddress(incomplete, auditRef = "audit-ref"))

        CheckYourAnswersSummary.isComplete(answers) mustBe false
      }
    }
  }

  "a section's rows" - {

    val outstanding = complete.update(HaveYouRegisteredForSelfAssessmentPage, true)
    val utrPage     = controllers.cwf1.routes.EnterUTRController.onPageLoad(userAnswersId, CheckMode)

    "must list an outstanding follow-up answer so that Check your answers can show it" in {
      val rows = CheckYourAnswersSummary.personalDetailsRows(outstanding).value.rows

      rows.map(_.key.content.asHtml.toString) must contain("cwf1.enterUTR.checkYourAnswersLabel")
    }

    "must give the page of an outstanding follow-up answer when follow-up answers are required" in {
      CheckYourAnswersSummary.personalDetailsRows(outstanding, requireFollowUpAnswers = true).left.value mustBe utrPage
    }

    "must give the page of a missing mandatory answer whether or not follow-up answers are required" in {
      val namePage = controllers.cwf1.routes.NameController.onPageLoad(userAnswersId, CheckMode)

      CheckYourAnswersSummary.personalDetailsRows(complete.delete(NamePage)).left.value mustBe namePage
      CheckYourAnswersSummary
        .personalDetailsRows(complete.delete(NamePage), requireFollowUpAnswers = true)
        .left
        .value mustBe namePage
    }
  }
}
