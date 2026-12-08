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

import models.*
import models.cwf1.AddressType
import pages.*
import pages.cwf1.*
import play.api.mvc.Call

import java.time.LocalDate
import javax.inject.{Inject, Singleton}

@Singleton
class Cwf1Navigator @Inject() () extends Navigator {

  protected val normalRoutes: Page => UserAnswers => Call = {
    case AreYouAnAgentPage                      =>
      ua =>
        ua.get(AreYouAnAgentPage) match {
          case Some(true)  =>
            controllers.cwf1.routes.AgentDetailsController
              .onPageLoad(ua.id, NormalMode)
          case Some(false) =>
            controllers.cwf1.routes.EnterNiNumberController
              .onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case AgentDetailsPage                       =>
      ua =>
        controllers.cwf1.routes.AddressLookupController
          .start(AddressType.Agent, ua.id)
    case HaveYouRegisteredForSelfAssessmentPage =>
      ua =>
        ua.get(HaveYouRegisteredForSelfAssessmentPage) match {
          case Some(true)  =>
            controllers.cwf1.routes.EnterUTRController
              .onPageLoad(ua.id, NormalMode)
          case Some(false) =>
            controllers.cwf1.routes.NameController
              .onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case DoYouHaveAPreviousLastNamePage         =>
      ua =>
        ua.get(DoYouHaveAPreviousLastNamePage) match {
          case Some(true)  =>
            controllers.cwf1.routes.EnterPreviousLastNameController
              .onPageLoad(ua.id, NormalMode)
          case Some(false) =>
            controllers.cwf1.routes.DateOfBirthController
              .onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case EnterPreviousLastNamePage              =>
      ua => controllers.cwf1.routes.DateOfBirthController.onPageLoad(ua.id, NormalMode)
    case DateOfBirthPage                        =>
      ua => controllers.cwf1.routes.ContactDetailsController.onPageLoad(ua.id, NormalMode)
    case EnterUTRPage                           =>
      ua => controllers.cwf1.routes.NameController.onPageLoad(ua.id, NormalMode)
    case HaveYouComeFromNonEuCountryPage        =>
      ua =>
        controllers.cwf1.routes.DoYouHaveABusinessNameController
          .onPageLoad(ua.id, NormalMode)
    case NamePage                               =>
      ua => controllers.cwf1.routes.DoYouHaveAPreviousLastNameController.onPageLoad(ua.id, NormalMode)
    case MoveAddressPage                        =>
      ua =>
        ua.get(MoveAddressPage) match {
          case Some(moveDate) if !LocalDate.parse(moveDate.toString).isBefore(LocalDate.now().minusYears(3)) =>
            controllers.cwf1.routes.AddressLookupController.start(AddressType.PreviousHome, ua.id)
          case Some(moveDate)                                                                                =>
            controllers.cwf1.routes.AreYouUkResidentController
              .onPageLoad(ua.id, NormalMode)
          case _                                                                                             =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case DoYouHaveABusinessNamePage             =>
      ua =>
        ua.get(DoYouHaveABusinessNamePage) match {
          case Some(true)  =>
            controllers.cwf1.routes.DoYouHaveABusinessNameController
              .onPageLoad(ua.id, NormalMode) // TODO change to enter business name
          case Some(false) =>
            controllers.cwf1.routes.SelfEmployedWorkController
              .onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case ContactDetailsPage                     =>
      ua =>
        controllers.cwf1.routes.AddressLookupController
          .start(AddressType.Home, ua.id)
    case SelfEmployedWorkPage                   =>
      ua => controllers.cwf1.routes.SelfEmploymentStartDateController.onPageLoad(ua.id, NormalMode)
    case SelfEmploymentStartDatePage            =>
      ua =>
        controllers.cwf1.routes.BusinessActivitiesController
          .onPageLoad(ua.id, NormalMode)
    case AreYouUkResidentPage                   =>
      ua =>
        ua.get(AreYouUkResidentPage) match {
          case Some(true)  =>
            controllers.cwf1.routes.DoYouHaveABusinessNameController.onPageLoad(ua.id, NormalMode)
          case Some(false) =>
            controllers.cwf1.routes.HaveYouComeFromNonEuCountryController.onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case IsBusinessAddressSameAsHomeAddressPage =>
      ua =>
        ua.get(IsBusinessAddressSameAsHomeAddressPage) match {
          case Some(true)  =>
            controllers.cwf1.routes.IsBusinessAddressSameAsHomeAddressController
              .onPageLoad(ua.id, NormalMode) // TODO: Redirect to work for another person or firm page
          case Some(false) =>
            controllers.cwf1.routes.AddressLookupController
              .start(AddressType.Business, ua.id)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case DoYouWorkForAnotherPersonOrFirmPage    =>
      ua =>
        ua.get(DoYouWorkForAnotherPersonOrFirmPage) match {
          case Some(true)  =>
            controllers.cwf1.routes.DoYouWorkForAnotherPersonOrFirmController
              .onPageLoad(ua.id, NormalMode) // TODO: Redirect to name of the person or firm page (DTR-9745)
          case Some(false) =>
            controllers.cwf1.routes.DoYouWorkForAnotherPersonOrFirmController
              .onPageLoad(ua.id, NormalMode) // TODO: Redirect to the next page in the journey (DTR-9745)
          case _           =>
            controllers.cwf1.routes.StartController.onPageLoad()
        }
    case EnterNiNumberPage                      =>
      ua => controllers.cwf1.routes.HaveYouRegisteredForSelfAssessmentController.onPageLoad(ua.id, NormalMode)
    case AgentAddressPage                       =>
      ua => controllers.cwf1.routes.EnterNiNumberController.onPageLoad(ua.id, NormalMode)
    case HomeAddressPage                        =>
      ua => controllers.cwf1.routes.MoveAddressController.onPageLoad(ua.id, NormalMode)
    case PreviousHomeAddressPage                =>
      ua => controllers.cwf1.routes.AreYouUkResidentController.onPageLoad(ua.id, NormalMode)
    case BusinessAddressPage                    =>
      ua =>
        controllers.cwf1.routes.DoYouHaveABusinessNameController
          .onPageLoad(ua.id, NormalMode) // TODO do you work for another person/firm
    case PersonOrFirmAddressPage                =>
      ua =>
        controllers.cwf1.routes.DoYouHaveABusinessNameController.onPageLoad(ua.id, NormalMode) // TODO CYA
        controllers.cwf1.routes.DoYouHaveABusinessNameController
          .onPageLoad(ua.id, NormalMode) // TODO do you work for another person/firm
    case PersonOrFirmAddressPage                =>
      ua => controllers.cwf1.routes.DoYouHaveABusinessNameController.onPageLoad(ua.id, NormalMode) // TODO CYA
    case BusinessActivitiesPage                 =>
      ua =>
        controllers.cwf1.routes.BusinessActivitiesController
          .onPageLoad(ua.id, NormalMode) // TODO: Redirect to Travel Page
    case PersonOrFirmNamePage                   =>
      ua =>
        controllers.cwf1.routes.PersonOrFirmNameController
          .onPageLoad(ua.id, NormalMode) // TODO DTR-9734 country or territory of the person or firm's address
    case _                                      =>
      _ => controllers.cwf1.routes.StartController.onPageLoad()
  }

  protected val checkRouteMap: Page => UserAnswers => Call = {
    case AreYouAnAgentPage                      => areYouAnAgentCheckRoute
    case HaveYouRegisteredForSelfAssessmentPage => haveYouRegisteredForSelfAssessmentCheckRoute
    case DoYouHaveABusinessNamePage             => doYouHaveABusinessNameCheckRoute
    case MoveAddressPage                        => moveAddressCheckRoute
    case AreYouUkResidentPage                   => areYouUkResidentCheckRoute
    case AgentDetailsPage                       => agentDetailsCheckRoute
    case IsBusinessAddressSameAsHomeAddressPage => isBusinessAddressSameAsHomeAddressCheckRoute
    case DoYouWorkForAnotherPersonOrFirmPage    => doYouWorkForAnotherPersonOrFirmCheckRoute
    case DoYouHaveAPreviousLastNamePage         => doYouHaveAPreviousLastNameCheckRoute
    case _                                      => checkYourAnswersRoute
  }

  private def checkYourAnswersRoute(ua: UserAnswers): Call =
    controllers.cwf1.routes.CheckYourAnswersController
      .onPageLoad(ua.id)

  private def areYouAnAgentCheckRoute(ua: UserAnswers): Call =
    ua.get(AreYouAnAgentPage) match {
      case Some(true) if ua.get(AgentDetailsPage).isEmpty   =>
        controllers.cwf1.routes.AgentDetailsController
          .onPageLoad(ua.id, CheckMode)
      case Some(false) if ua.get(EnterNiNumberPage).isEmpty =>
        controllers.cwf1.routes.EnterNiNumberController
          .onPageLoad(ua.id, CheckMode)
      case Some(_)                                          =>
        checkYourAnswersRoute(ua)
      case None                                             =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def agentDetailsCheckRoute(ua: UserAnswers): Call =
    ua.get(AgentDetailsPage) match {
      case Some(_) if ua.get(AgentAddressPage).isEmpty =>
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Agent, ua.id)
      case Some(_)                                     =>
        checkYourAnswersRoute(ua)
      case None                                        =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def haveYouRegisteredForSelfAssessmentCheckRoute(ua: UserAnswers): Call =
    ua.get(HaveYouRegisteredForSelfAssessmentPage) match {
      case Some(true) if ua.get(EnterUTRPage).isEmpty =>
        controllers.cwf1.routes.EnterUTRController
          .onPageLoad(ua.id, CheckMode)
      case Some(_)                                    =>
        checkYourAnswersRoute(ua)
      case None                                       =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def moveAddressCheckRoute(ua: UserAnswers): Call =
    ua.get(MoveAddressPage) match {
      case Some(moveDate)
          if !LocalDate.parse(moveDate.toString).isBefore(LocalDate.now().minusYears(3)) && ua
            .get(PreviousHomeAddressPage)
            .isEmpty =>
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PreviousHome, ua.id)
      case Some(_) =>
        checkYourAnswersRoute(ua)
      case None    =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def doYouHaveABusinessNameCheckRoute(ua: UserAnswers): Call =
    ua.get(DoYouHaveABusinessNamePage) match {
      case Some(true) if ua.get(BusinessNamePage).isEmpty =>
        controllers.cwf1.routes.BusinessNameController
          .onPageLoad(ua.id, CheckMode)
      case Some(_)                                        =>
        checkYourAnswersRoute(ua)
      case None                                           =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def areYouUkResidentCheckRoute(ua: UserAnswers): Call =
    ua.get(AreYouUkResidentPage) match {
      case Some(false) if ua.get(HaveYouComeFromNonEuCountryPage).isEmpty =>
        controllers.cwf1.routes.HaveYouComeFromNonEuCountryController
          .onPageLoad(ua.id, CheckMode)
      case Some(_)                                                        =>
        checkYourAnswersRoute(ua)
      case None                                                           =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def isBusinessAddressSameAsHomeAddressCheckRoute(ua: UserAnswers): Call =
    ua.get(IsBusinessAddressSameAsHomeAddressPage) match {
      case Some(false) if ua.get(BusinessAddressPage).isEmpty =>
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Business, ua.id)
      case Some(_)                                            =>
        checkYourAnswersRoute(ua)
      case None                                               =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def doYouWorkForAnotherPersonOrFirmCheckRoute(ua: UserAnswers): Call =
    ua.get(DoYouWorkForAnotherPersonOrFirmPage) match {
      case Some(true) if ua.get(PersonOrFirmNamePage).isEmpty =>
        controllers.cwf1.routes.PersonOrFirmNameController.onPageLoad(ua.id, CheckMode)
      case Some(true)                                         =>
        checkYourAnswersRoute(ua)
      case Some(false)                                        =>
        checkYourAnswersRoute(ua)
      case None                                               =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }

  private def doYouHaveAPreviousLastNameCheckRoute(ua: UserAnswers): Call =
    ua.get(DoYouHaveAPreviousLastNamePage) match {
      case Some(true) if ua.get(EnterPreviousLastNamePage).isEmpty =>
        controllers.cwf1.routes.EnterPreviousLastNameController
          .onPageLoad(ua.id, CheckMode)
      case Some(_)                                                 =>
        checkYourAnswersRoute(ua)
      case None                                                    =>
        controllers.cwf1.routes.StartController.onPageLoad()
    }
}
