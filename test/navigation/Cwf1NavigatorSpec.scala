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
import models.cwf1.{AddressType, AgentDetails, Name}
import pages.*
import pages.cwf1.*

import java.time.LocalDate

class Cwf1NavigatorSpec extends SpecBase {

  val navigator                   = new Cwf1Navigator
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

  "Cwf1Navigator" - {

    "in Normal mode" - {

      "must go from a page that doesn't exist in the route map to Index" in {
        case object UnknownPage extends Page
        navigator.nextPage(UnknownPage, NormalMode, emptyUserAnswers) mustBe controllers.cwf1.routes.StartController
          .onPageLoad()
      }

      "when authorised agent page" - {
        "must go from authorised agent page to agent details page when answer is 'yes'" in {
          val userAnswers = emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.AgentDetailsController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go from authorised agent page to Nino number page when answer is 'no'" in {
          val userAnswers = emptyUserAnswers.set(AreYouAnAgentPage, false).success.value
          navigator.nextPage(
            AreYouAnAgentPage,
            NormalMode,
            userAnswers
          ) mustBe controllers.cwf1.routes.EnterNiNumberController
            .onPageLoad(
              journeyId = userAnswersId,
              mode = NormalMode
            )
        }

        "must go from authorised agent to Index when answer is empty" in {
          val userAnswers = emptyUserAnswers
          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe controllers.cwf1.routes.StartController
            .onPageLoad()
        }
      }

      "when have you registered before page" - {
        "must go from have you registered before to enter utr when answer is 'yes'" in {
          val userAnswers = emptyUserAnswers.set(HaveYouRegisteredForSelfAssessmentPage, true).success.value
          navigator.nextPage(
            HaveYouRegisteredForSelfAssessmentPage,
            NormalMode,
            userAnswers
          ) mustBe controllers.cwf1.routes.EnterUTRController
            .onPageLoad(journeyId = userAnswersId, mode = NormalMode)
        }

        "must go from have you registered before page to enter name when answer is 'no'" in {
          val userAnswers = emptyUserAnswers.set(HaveYouRegisteredForSelfAssessmentPage, false).success.value

          navigator.nextPage(HaveYouRegisteredForSelfAssessmentPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.NameController.onPageLoad(userAnswersId, NormalMode)
        }

        "must go from have you registered before page to Index when answer is empty" in {
          val userAnswers = emptyUserAnswers
          navigator.nextPage(
            HaveYouRegisteredForSelfAssessmentPage,
            NormalMode,
            userAnswers
          ) mustBe controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when do you have a previous last name page" - {
        "must go to enter previous last name form when answer is 'yes'" in {
          val userAnswers = emptyUserAnswers.set(DoYouHaveAPreviousLastNamePage, true).success.value

          navigator.nextPage(DoYouHaveAPreviousLastNamePage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.EnterPreviousLastNameController.onPageLoad(userAnswersId, NormalMode)
        }

        "must go to date of birth page when answer is 'no'" in {
          val userAnswers = emptyUserAnswers.set(DoYouHaveAPreviousLastNamePage, false).success.value

          navigator.nextPage(DoYouHaveAPreviousLastNamePage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.DateOfBirthController.onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Index when answer is missing" in {
          navigator.nextPage(DoYouHaveAPreviousLastNamePage, NormalMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when enter UTR page" - {
        "must go to enter name page" in {
          val userAnswers = emptyUserAnswers.set(EnterUTRPage, "1234567890").success.value

          navigator.nextPage(EnterUTRPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.NameController.onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when have you come from non Eu country page" - {
        "must go to do you have business name page when answer is 'yes'" in {
          val userAnswers = emptyUserAnswers.set(HaveYouComeFromNonEuCountryPage, true).success.value

          navigator.nextPage(HaveYouComeFromNonEuCountryPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.DoYouHaveABusinessNameController.onPageLoad(userAnswersId, NormalMode)
        }
        "must go to do you have business name page when answer is 'no'" in {
          val userAnswers = emptyUserAnswers.set(HaveYouComeFromNonEuCountryPage, false).success.value

          navigator.nextPage(HaveYouComeFromNonEuCountryPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.DoYouHaveABusinessNameController.onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when enter name page" - {
        "must go to do you have previous page" in {
          val userAnswers = emptyUserAnswers.set(NamePage, Name("John", "Joe")).success.value

          navigator.nextPage(NamePage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.DoYouHaveAPreviousLastNameController.onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when did you move to your address" - {
        "must go to previous address page when the move date is within 3 years" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(1))
            .success
            .value

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.AddressLookupController
              .start(AddressType.PreviousHome, userAnswers.id)
        }

        "must go to are you uk resident page when the move date is more than 3 years ago" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(4))
            .success
            .value

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.AreYouUkResidentController
              .onPageLoad(userAnswers.id, NormalMode)
        }

        "must go to StartController when MoveAddressPage is empty" in {
          val userAnswers = emptyUserAnswers

          navigator.nextPage(MoveAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when agent details page" - {
        "must go from agent details page to country of territory of agent's address page" in {
          navigator.nextPage(AgentDetailsPage, NormalMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.AddressLookupController.start(AddressType.Agent, userAnswersId)
        }
      }

      "when contact details page" - {
        "must go from contact details page to country of territory of home address page" in {
          navigator.nextPage(ContactDetailsPage, NormalMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.AddressLookupController.start(AddressType.Home, userAnswersId)
        }
      }

      "when are you uk resident page" - {
        "must go from are you uk resident page to does your business have a name page when answer is 'yes'" in {
          navigator.nextPage(
            AreYouUkResidentPage,
            NormalMode,
            emptyUserAnswers.set(AreYouUkResidentPage, true).success.value
          ) mustBe
            controllers.cwf1.routes.DoYouHaveABusinessNameController.onPageLoad(userAnswersId, NormalMode)
        }

        "must go from are you uk resident page to Did you come from the EU page when answer is 'no'" in {
          navigator.nextPage(
            AreYouUkResidentPage,
            NormalMode,
            emptyUserAnswers.set(AreYouUkResidentPage, false).success.value
          ) mustBe
            controllers.cwf1.routes.HaveYouComeFromNonEuCountryController.onPageLoad(userAnswersId, NormalMode)
        }

        "must go from are you uk resident page to Index when answer is empty" in {
          navigator.nextPage(AreYouUkResidentPage, NormalMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when do you have a business name page" - {
        "must go to business name page when answer is 'yes'" in {
          val userAnswers = emptyUserAnswers.set(DoYouHaveABusinessNamePage, true).success.value

          navigator.nextPage(DoYouHaveABusinessNamePage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.BusinessNameController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to self employed work page when answer is 'no'" in {
          val userAnswers = emptyUserAnswers.set(DoYouHaveABusinessNamePage, false).success.value

          navigator.nextPage(DoYouHaveABusinessNamePage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.SelfEmployedWorkController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Index when answer is missing" in {
          navigator.nextPage(DoYouHaveABusinessNamePage, NormalMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }
      "when enter business name page" - {
        "must go to self employed work you do page" in {
          val userAnswers = emptyUserAnswers.set(BusinessNamePage, "BS").success.value

          navigator.nextPage(BusinessNamePage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.SelfEmployedWorkController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }
      "when agent address page" - {
        "must go to NI number page" in {
          val userAnswers = emptyUserAnswers.set(AgentAddressPage, confirmed).success.value

          navigator.nextPage(AgentAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.EnterNiNumberController
              .onPageLoad(userAnswersId, NormalMode) // TODO change to NI Number
        }
      }
      "when home address page" - {
        "must go to move address page" in {
          val userAnswers = emptyUserAnswers.set(HomeAddressPage, confirmed).success.value

          navigator.nextPage(HomeAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.MoveAddressController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }
      "when previous home address page" - {
        "must go to are you uk resident page" in {
          val userAnswers = emptyUserAnswers.set(PreviousHomeAddressPage, confirmed).success.value

          navigator.nextPage(PreviousHomeAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.AreYouUkResidentController
              .onPageLoad(userAnswersId, NormalMode) // TODO change to enter business name
        }
      }
      "when business address page" - {
        "must go to do you work for person or firm page" in {
          val userAnswers = emptyUserAnswers.set(BusinessAddressPage, confirmed).success.value

          navigator.nextPage(BusinessAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.DoYouWorkForAnotherPersonOrFirmController
              .onPageLoad(userAnswersId, NormalMode)
        }
      }
      "when person or firm address page" - {
        "must go to CYA page" in {
          val userAnswers = emptyUserAnswers.set(PersonOrFirmAddressPage, confirmed).success.value

          navigator.nextPage(PersonOrFirmAddressPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }
      }
      "when enter NI page" - {
        "must go to have you registered before page" in {
          val userAnswers = emptyUserAnswers.set(EnterNiNumberPage, "QQ123456C").success.value

          navigator.nextPage(EnterNiNumberPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.HaveYouRegisteredForSelfAssessmentController.onPageLoad(userAnswersId, NormalMode)
        }
      }

      "when do you work for another person or firm page" - {
        "must go to name of the person or firm page when answer is 'yes'" in {
          val userAnswers = emptyUserAnswers.set(DoYouWorkForAnotherPersonOrFirmPage, true).success.value

          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.DoYouWorkForAnotherPersonOrFirmController
              .onPageLoad(userAnswersId, NormalMode) // TODO change to name of the person or firm page
        }

        "must go to the next page in the journey when answer is 'no'" in {
          val userAnswers = emptyUserAnswers.set(DoYouWorkForAnotherPersonOrFirmPage, false).success.value

          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, NormalMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Index when answer is missing" in {
          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, NormalMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }
    }

    "in Check mode" - {

      "when Authorised Agent Page" - {

        "must go to Agent Details page when yes is selected for Authorised Agent" in {
          val userAnswers = emptyUserAnswers
            .set(AreYouAnAgentPage, true)
            .success
            .value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.AgentDetailsController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Check Your Answers when yes is selected and Agent Details already exists" in {
          val userAnswers = emptyUserAnswers
            .set(AreYouAnAgentPage, true)
            .success
            .value
            .set(AgentDetailsPage, AgentDetails("Jon", Some("12343445")))
            .success
            .value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to No NINO page when no is selected" in {
          val userAnswers = emptyUserAnswers
            .set(AreYouAnAgentPage, false)
            .success
            .value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.EnterNiNumberController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Check Your Answers when no is selected and NINO already exists" in {
          val userAnswers = emptyUserAnswers
            .set(AreYouAnAgentPage, false)
            .success
            .value
            .set(EnterNiNumberPage, "123456789")
            .success
            .value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Index when answer is missing" in {
          navigator.nextPage(AreYouAnAgentPage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when Agent Details page" - {
        "must go to Address Lookup when agent address is missing" in {
          val userAnswers = emptyUserAnswers
            .set(AgentDetailsPage, AgentDetails("Name", Some("ref")))
            .success
            .value

          navigator.nextPage(AgentDetailsPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.AddressLookupController.change(AddressType.Agent, userAnswersId)
        }

        "must go to Check Your Answers when agent address is present" in {
          val userAnswers = emptyUserAnswers
            .set(AgentDetailsPage, AgentDetails("Name", Some("ref")))
            .success
            .value
            .set(AgentAddressPage, ConfirmedAddress(AddressDetails(Seq("1 Test Street")), auditRef = "audit-reference"))
            .success
            .value

          navigator.nextPage(AgentDetailsPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Start when agent details are missing" in {
          navigator.nextPage(AgentDetailsPage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when Have Registered Before" - {

        "must go to Enter UTR when yes is selected and utr is missing" in {
          val userAnswers = emptyUserAnswers
            .set(HaveYouRegisteredForSelfAssessmentPage, true)
            .success
            .value

          navigator.nextPage(HaveYouRegisteredForSelfAssessmentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.EnterUTRController.onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Check Your Answers when yes is selected and utr already exists" in {
          val userAnswers = emptyUserAnswers
            .set(HaveYouRegisteredForSelfAssessmentPage, true)
            .success
            .value
            .set(EnterUTRPage, "1234567890")
            .success
            .value

          navigator.nextPage(HaveYouRegisteredForSelfAssessmentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when no is selected" in {
          val userAnswers = emptyUserAnswers
            .set(HaveYouRegisteredForSelfAssessmentPage, false)
            .success
            .value

          navigator.nextPage(HaveYouRegisteredForSelfAssessmentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Index when answer is missing" in {
          navigator.nextPage(HaveYouRegisteredForSelfAssessmentPage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when did you move to your address" - {
        "must go to Previous Home Address when the move date is within 3 years and PreviousHomeAddressPage is empty" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(1))
            .success
            .value

          navigator.nextPage(MoveAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.AddressLookupController.change(AddressType.PreviousHome, userAnswers.id)
        }

        "must go to Check Your Answers when the move date is within 3 years and PreviousHomeAddressPage is populated" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(1))
            .success
            .value
            .set(
              PreviousHomeAddressPage,
              ConfirmedAddress(AddressDetails(Seq("1 Test Street")), auditRef = "audit-reference")
            )
            .success
            .value

          navigator.nextPage(MoveAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when the move date is more than 3 years ago" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(4))
            .success
            .value

          navigator.nextPage(MoveAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when the move date is more than 3 years ago and EnterUTRPage is populated" in {
          val userAnswers = emptyUserAnswers
            .set(MoveAddressPage, LocalDate.now().minusYears(4))
            .success
            .value
            .set(EnterUTRPage, "1234567890")
            .success
            .value

          navigator.nextPage(MoveAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to StartController when MoveAddressPage is empty" in {
          val userAnswers = emptyUserAnswers

          navigator.nextPage(MoveAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when have a business name" - {

        "must go to enter business name when yes is selected and business name is missing" in {
          val userAnswers = emptyUserAnswers
            .set(DoYouHaveABusinessNamePage, true)
            .success
            .value

          navigator.nextPage(DoYouHaveABusinessNamePage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.BusinessNameController
              .onPageLoad(userAnswers.id, CheckMode)
        }

        "must go to Check Your Answers when yes is selected and business name already exists" in {
          val userAnswers = emptyUserAnswers
            .set(DoYouHaveABusinessNamePage, true)
            .success
            .value
            .set(BusinessNamePage, "Business Name")
            .success
            .value

          navigator.nextPage(DoYouHaveABusinessNamePage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when no is selected" in {
          val userAnswers = emptyUserAnswers
            .set(DoYouHaveABusinessNamePage, false)
            .success
            .value

          navigator.nextPage(DoYouHaveABusinessNamePage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Index when answer is missing" in {
          navigator.nextPage(DoYouHaveABusinessNamePage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when do you work for another person or firm page" - {
        "must go to name of the person or firm page when yes is selected and name is missing" in {
          val userAnswers = emptyUserAnswers.set(DoYouWorkForAnotherPersonOrFirmPage, true).success.value

          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.PersonOrFirmNameController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to name of the person or firm page when yes is selected and name is present" in {
          val userAnswers = emptyUserAnswers
            .set(DoYouWorkForAnotherPersonOrFirmPage, true)
            .success
            .value
            .set(PersonOrFirmNamePage, "firm")
            .success
            .value

          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when no is selected" in {
          val userAnswers = emptyUserAnswers.set(DoYouWorkForAnotherPersonOrFirmPage, false).success.value

          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to StartController when answer is missing" in {
          navigator.nextPage(DoYouWorkForAnotherPersonOrFirmPage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when is business address same as home address page" - {
        "must go to the business address lookup when no is selected and business address is missing" in {
          val userAnswers = emptyUserAnswers.set(IsBusinessAddressSameAsHomeAddressPage, false).success.value

          navigator.nextPage(IsBusinessAddressSameAsHomeAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.AddressLookupController.change(AddressType.Business, userAnswers.id)
        }

        "must go to Check Your Answers when no is selected and business address already exists" in {
          val businessAddress = ConfirmedAddress(AddressDetails(Seq("1 Test Street")), auditRef = "audit-reference")
          val userAnswers     = emptyUserAnswers
            .set(IsBusinessAddressSameAsHomeAddressPage, false)
            .success
            .value
            .set(BusinessAddressPage, businessAddress)
            .success
            .value

          navigator.nextPage(IsBusinessAddressSameAsHomeAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when yes is selected" in {
          val userAnswers = emptyUserAnswers.set(IsBusinessAddressSameAsHomeAddressPage, true).success.value

          navigator.nextPage(IsBusinessAddressSameAsHomeAddressPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to StartController when answer is missing" in {
          navigator.nextPage(IsBusinessAddressSameAsHomeAddressPage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController.onPageLoad()
        }
      }

      "when are you uk resident page" - {
        "must go to Have You Come From Non Eu Country when false is selected and value is missing" in {
          val userAnswers = emptyUserAnswers.set(AreYouUkResidentPage, false).success.value

          navigator.nextPage(AreYouUkResidentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.HaveYouComeFromNonEuCountryController
              .onPageLoad(userAnswers.id, CheckMode)
        }

        "must go to Check Your Answers when false is selected and value is present" in {
          val userAnswers = emptyUserAnswers
            .set(AreYouUkResidentPage, false)
            .success
            .value
            .set(HaveYouComeFromNonEuCountryPage, true)
            .success
            .value

          navigator.nextPage(AreYouUkResidentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when true is selected" in {
          val userAnswers = emptyUserAnswers.set(AreYouUkResidentPage, true).success.value

          navigator.nextPage(AreYouUkResidentPage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Start page when Are You UK Resident page is not answered" in {
          navigator.nextPage(AreYouUkResidentPage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController
              .onPageLoad()
        }
      }

      "when do you have a previous last name page" - {
        "must go to Enter Previous Last Name page when true is selected and last name is missing" in {
          val userAnswers = emptyUserAnswers.set(DoYouHaveAPreviousLastNamePage, true).success.value

          navigator.nextPage(DoYouHaveAPreviousLastNamePage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.EnterPreviousLastNameController
              .onPageLoad(userAnswers.id, CheckMode)
        }

        "must go to Check Your Answers page when true is selected and last name is present" in {
          val userAnswers = emptyUserAnswers
            .set(DoYouHaveAPreviousLastNamePage, true)
            .success
            .value
            .set(EnterPreviousLastNamePage, "Last Name")
            .success
            .value

          navigator.nextPage(DoYouHaveAPreviousLastNamePage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Check Your Answers when false is selected" in {
          val userAnswers = emptyUserAnswers.set(DoYouHaveAPreviousLastNamePage, false).success.value

          navigator.nextPage(DoYouHaveAPreviousLastNamePage, CheckMode, userAnswers) mustBe
            controllers.cwf1.routes.CheckYourAnswersController
              .onPageLoad(userAnswersId)
        }

        "must go to Start page when Do You Have A Previous Last Name is not answered" in {
          navigator.nextPage(DoYouHaveAPreviousLastNamePage, CheckMode, emptyUserAnswers) mustBe
            controllers.cwf1.routes.StartController
              .onPageLoad()
        }
      }

      "must go from an unknown page to the CWF1 Check Your Answers page" in {
        case object UnknownPage extends Page

        navigator.nextPage(UnknownPage, CheckMode, emptyUserAnswers) mustBe
          controllers.cwf1.routes.CheckYourAnswersController
            .onPageLoad(userAnswersId)
      }
    }
  }
}
