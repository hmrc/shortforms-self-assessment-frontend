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
import models.ceaseTrading.Name
import pages.*
import pages.ceaseTrading.*

import java.time.LocalDate

class CeaseTradingNavigatorSpec extends SpecBase {

  val navigator                   = new CeaseTradingNavigator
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

      "when AreYouAnAgent page" - {

        "must go to agent details page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AgentDetailsController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to WhyStopSelfEmployment page when answer is no" in {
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

      "when WhyStopSelfEmployment page" - {

        "must go to stop being self employed date page" in {
          navigator.nextPage(
            WhyStopSelfEmploymentPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.SelfEmploymentStopDateController
              .onPageLoad(
                userAnswersId,
                NormalMode
              )
        }
      }

      "when Do You Have UTR page" - {
        // TODO: Change to What is your UTR page
        "must go to Do You Have UTR page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHaveUtrPage, true).success.value

          navigator.nextPage(DoYouHaveUtrPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHaveUtrController
              .onPageLoad(userAnswersId, NormalMode)
        }
        "must go to Do You Have UTR page when answer is no" in {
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

      "when What is your name page" - {
        // TODO: Change to Do you have a previous name page
        "must go to Do you have a previous name page" in {
          val userAnswers =
            emptyUserAnswers.set(NamePage, Name("Jorja", "Smith")).success.value

          navigator.nextPage(NamePage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.NameController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }
      "when agent address page" - {
        "must go to why stopping self employment page" in {
          val userAnswers = emptyUserAnswers.set(AgentAddressPage, confirmed).success.value

          navigator.nextPage(AgentAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }
      "when home address page" - {
        "must go to move address page" in {
          val userAnswers = emptyUserAnswers.set(HomeAddressPage, confirmed).success.value

          navigator.nextPage(HomeAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }
      "when previous home address page" - {
        "must go to contact details page" in {
          val userAnswers = emptyUserAnswers.set(PreviousHomeAddressPage, confirmed).success.value

          navigator.nextPage(PreviousHomeAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when Trade page" - {
        "must go to Trade page" in {
          navigator.nextPage(TradePage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.TradeController
              .onPageLoad(userAnswersId, NormalMode) // TODO: change it to ni number page once its built
        }
      }

      "when date of birth page" - {
        // TODO: Change to home address page
        "must go to home address page" in {
          val userAnswers =
            emptyUserAnswers.set(DateOfBirthPage, LocalDate.of(2026, 1, 1)).success.value

          navigator.nextPage(DateOfBirthPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DateOfBirthController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when ContactDetails page" - {

        "must go to ContactDetails page" in {
          navigator.nextPage(ContactDetailsPage, NormalMode, emptyUserAnswers) mustBe
            controllers.ceaseTrading.routes.ContactDetailsController
              .onPageLoad(userAnswersId, NormalMode) // TODO: change to CYA page once its built
        }
      }

      "when Do You Have Previous Name" - {
        // TODO: Change to What is your previous name page
        "must go to Do You Have Previous Name page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, true).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController
              .onPageLoad(userAnswersId, NormalMode)
        }
        // TODO: Change to What is your DOB page
        "must go to Do You Have Previous Name page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, false).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController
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

      "when EnterPreviousNamePage page" - {

        "must go to date of birth page" in {
          navigator.nextPage(
            EnterPreviousNamePage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.EnterPreviousNameController
              .onPageLoad(
                userAnswersId,
                NormalMode
              )
        }
      }

      "when did you move to your address" - {
        "must go to previous address page when the move date is within 3 years" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(1))
            .success
            .value

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.MoveAddressController
              .onPageLoad(userAnswers.id, NormalMode) // TODO previous address page
        }

        "must go to contact details page when the move date is more than 3 years ago" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(4))
            .success
            .value

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.MoveAddressController
              .onPageLoad(userAnswers.id, NormalMode) // TODO contact details page
        }

        "must go to StartController when MoveAddressPage is empty" in {
          val userAnswers = emptyUserAnswers

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.StartController.onPageLoad()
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
            .onPageLoad(userAnswersId, CheckMode) // TODO: Change this to CYA Page once its built
      }

      "when AreYouAnAgent page" - {

        "must go to agent details page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AgentDetailsController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Cya page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, false).success.value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode) // TODO: Change this to CYA Page once its built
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

        "must go to self employment stop date page in CheckMode" in {
          navigator.nextPage(
            WhyStopSelfEmploymentPage,
            CheckMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.SelfEmploymentStopDateController
              .onPageLoad(userAnswersId, CheckMode) // TODO: changes for routing as per wiring ticket
        }
      }

      "when Do you have a UTR page" - {
        // TODO: Change to What is your UTR page
        "must go to Do You Have UTR page when answer is yes and the UTR is missing" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHaveUtrPage, true).success.value

          navigator.nextPage(DoYouHaveUtrPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHaveUtrController
              .onPageLoad(userAnswersId, CheckMode)
        }
        // TODO: Change this to CYA Page once it's built
        "must go to Check Your Answers when answer is no and" in {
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

      "When Do you have a previous name page" - {
        // TODO: Change to Enter Previous name page
        "must go to Do you have a previous name page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(DoYouHavePreviousNamePage, true).success.value

          navigator.nextPage(DoYouHavePreviousNamePage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController
              .onPageLoad(userAnswersId, CheckMode)
        }

        // TODO: Change this to CYA Page once it's built
        "must go to Check Your Answers when answer is no" in {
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
