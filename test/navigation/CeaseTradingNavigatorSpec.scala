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

package navigation

import base.SpecBase
import models.*
import models.address.{AddressDetails, ConfirmedAddress, Country}
import models.ceaseTrading.{AddressType, Name}
import pages.*
import pages.ceaseTrading.*

import java.time.LocalDate

class CeaseTradingNavigatorSpec extends SpecBase {

  val navigator = new CeaseTradingNavigator

  val confirmed: ConfirmedAddress = ConfirmedAddress(
    AddressDetails(
      Seq("1 Test Street"),
      town = Some("Town"),
      postcode = Some("AA1 1AA"),
      country = Some(Country("GB", "United Kingdom"))
    ),
    auditRef = "audit-reference",
    id = Some("GB-address-id")
  )

  "CeaseTradingNavigator" - {

    "in Normal mode" - {

      "must go to Start page when page doesn't exist in route map" in {
        case object UnknownPage extends Page

        navigator.nextPage(
          UnknownPage,
          NormalMode,
          emptyUserAnswers
        ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
      }

      "when are you an agent page" - {

        "must go to agent details page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AgentDetailsController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to why stop self employment page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, false).success.value

          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            AreYouAnAgentPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when AgentDetails page" - {
        "must go to agent address lookup" in {
          navigator.nextPage(AgentDetailsPage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.AddressLookupController
              .start(AddressType.Agent, userAnswersId)
        }
      }

      "when AgentAddress page" - {
        "must go to why stop self employment page page" in {
          val userAnswers =
            emptyUserAnswers.set(AgentAddressPage, confirmed).success.value

          navigator.nextPage(AgentAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when WhyStopSelfEmployment page" - {
        "must go to self employment stop date page" in {
          navigator.nextPage(
            WhyStopSelfEmploymentPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.SelfEmploymentStopDateController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when SelfEmploymentStopDate page" - {
        "must go to Trade page" in {
          navigator.nextPage(
            SelfEmploymentStopDatePage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.TradeController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when Trade page" - {
        "must go to enter ni number page" in {
          navigator.nextPage(TradePage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.EnterNiNumberController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when EnterNiNumber page" - {
        "must go to do you have utr page" in {
          navigator.nextPage(EnterNiNumberPage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHaveUtrController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when DoYouHaveUtr page" - {

        "must go to enter utr page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHaveUtrPage, true).success.value

          navigator.nextPage(DoYouHaveUtrPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.EnterUTRController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Name page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHaveUtrPage, false).success.value

          navigator.nextPage(DoYouHaveUtrPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.NameController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            DoYouHaveUtrPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when EnterUTR page" - {
        "must go to Name page" in {
          navigator.nextPage(EnterUTRPage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.NameController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when Name page" - {
        "must go to do you have previous name page" in {
          val userAnswers =
            emptyUserAnswers.set(NamePage, Name("Jorja", "Smith")).success.value

          navigator.nextPage(NamePage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when DoYouHavePreviousName page" - {

        "must go to enter previous name page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, true).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.EnterPreviousNameController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to date of birth page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, false).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DateOfBirthController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            DoYouHavePreviousNamePage,
            NormalMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when EnterPreviousName page" - {
        "must go to date of birth page" in {
          navigator.nextPage(
            EnterPreviousNamePage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.DateOfBirthController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when DateOfBirth page" - {
        "must go to home address lookup" in {
          navigator.nextPage(
            DateOfBirthPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.AddressLookupController
              .start(AddressType.Home, userAnswersId)
        }
      }

      "when HomeAddress page" - {
        "must go to move address page" in {
          val userAnswers =
            emptyUserAnswers.set(HomeAddressPage, confirmed).success.value

          navigator.nextPage(HomeAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.MoveAddressController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when PreviousHomeAddress page" - {
        "must go to ContactDetails page" in {
          val userAnswers =
            emptyUserAnswers.set(PreviousHomeAddressPage, confirmed).success.value

          navigator.nextPage(PreviousHomeAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.ContactDetailsController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when MoveAddress page" - {

        "must go to previous home address lookup when the move date is within 3 years" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(1))
            .success
            .value

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AddressLookupController
              .start(AddressType.PreviousHome, userAnswers.id)
        }

        "must go to contact details page when the move date is more than 3 years ago" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(4))
            .success
            .value

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.ContactDetailsController
              .onPageLoad(userAnswers.id, NormalMode)
        }

        "must go to Start page when MoveAddress page is empty" in {
          navigator.nextPage(
            MoveAddressPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when ContactDetails page" - {
        "must go to check your answers page" in {
          navigator.nextPage(ContactDetailsPage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }
      }
    }

    "in Check mode" - {

      "must go to CYA page when page doesn't exist in check route map" in {
        case object UnknownPage extends Page

        navigator.nextPage(
          UnknownPage,
          CheckMode,
          emptyUserAnswers
        ) mustBe
          controllers.ceaseTrading.routes.AreYouAnAgentController
            .onPageLoad(userAnswersId, CheckMode)
      }

      "when AreYouAnAgent page" - {

        "must go to agent details page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AgentDetailsController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to CYA page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, false).success.value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            AreYouAnAgentPage,
            CheckMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when WhyStopSelfEmployment page" - {
        "must go to SelfEmploymentStopDate page in CheckMode" in {
          navigator.nextPage(
            WhyStopSelfEmploymentPage,
            CheckMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.SelfEmploymentStopDateController
              .onPageLoad(userAnswersId, CheckMode)
        }
      }

      "when DoYouHaveUtr page" - {

        "must go to DoYouHaveUtr page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHaveUtrPage, true).success.value

          navigator.nextPage(DoYouHaveUtrPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHaveUtrController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to CYA page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHaveUtrPage, false).success.value

          navigator.nextPage(DoYouHaveUtrPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            DoYouHaveUtrPage,
            CheckMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when DoYouHavePreviousName page" - {

        "must go to DoYouHavePreviousName page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, true).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to CYA page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, false).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            DoYouHavePreviousNamePage,
            CheckMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }
    }
  }
}
