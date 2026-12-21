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
import models.ceaseTrading.AddressType
import pages.*
import pages.ceaseTrading.*
import play.api.mvc.Call

import java.time.LocalDate
import javax.inject.{Inject, Singleton}

@Singleton
class CeaseTradingNavigator @Inject() () extends Navigator {

  protected val normalRoutes: Page => UserAnswers => Call = {
    case AreYouAnAgentPage          =>
      areYouAnAgentNormalRoute
    case AgentDetailsPage           =>
      ua => controllers.ceaseTrading.routes.AddressLookupController.start(AddressType.Agent, ua.id)
    case AgentAddressPage           =>
      ua => controllers.ceaseTrading.routes.WhyStopSelfEmploymentController.onPageLoad(ua.id, NormalMode)
    case WhyStopSelfEmploymentPage  =>
      ua => controllers.ceaseTrading.routes.SelfEmploymentStopDateController.onPageLoad(ua.id, NormalMode)
    case SelfEmploymentStopDatePage =>
      ua => controllers.ceaseTrading.routes.TradeController.onPageLoad(ua.id, NormalMode)
    case TradePage                  =>
      ua => controllers.ceaseTrading.routes.EnterNiNumberController.onPageLoad(ua.id, NormalMode)
    case EnterNiNumberPage          =>
      ua => controllers.ceaseTrading.routes.DoYouHaveUtrController.onPageLoad(ua.id, NormalMode)
    case DoYouHaveUtrPage           =>
      doYouHaveUtrNormalRoute
    case EnterUTRPage               =>
      ua => controllers.ceaseTrading.routes.NameController.onPageLoad(ua.id, NormalMode)
    case NamePage                   =>
      ua => controllers.ceaseTrading.routes.DoYouHavePreviousNameController.onPageLoad(ua.id, NormalMode)
    case DoYouHavePreviousNamePage  =>
      doYouHavePreviousNameNormalRoute
    case EnterPreviousNamePage      =>
      ua => controllers.ceaseTrading.routes.DateOfBirthController.onPageLoad(ua.id, NormalMode)
    case DateOfBirthPage            =>
      ua => controllers.ceaseTrading.routes.AddressLookupController.start(AddressType.Home, ua.id)
    case HomeAddressPage            =>
      ua => controllers.ceaseTrading.routes.MoveAddressController.onPageLoad(ua.id, NormalMode)
    case PreviousHomeAddressPage    =>
      ua => controllers.ceaseTrading.routes.ContactDetailsController.onPageLoad(ua.id, NormalMode)
    case MoveAddressPage            =>
      moveAddressNormalRoute
    case ContactDetailsPage         =>
      ua => controllers.ceaseTrading.routes.CheckYourAnswersController.onPageLoad(ua.id)
    case _                          =>
      _ => controllers.ceaseTrading.routes.StartController.onPageLoad()
  }

  protected val checkRouteMap: Page => UserAnswers => Call = {
    case AreYouAnAgentPage          => areYouAnAgentCheckRoute
    case WhyStopSelfEmploymentPage  =>
      ua =>
        controllers.ceaseTrading.routes.SelfEmploymentStopDateController
          .onPageLoad(ua.id, CheckMode) // TODO: changes for routing as per wiring ticket
    case SelfEmploymentStopDatePage =>
      ua =>
        controllers.ceaseTrading.routes.SelfEmploymentStopDateController
          .onPageLoad(ua.id, CheckMode) // TODO: changes for routing as per wiring ticket
    case DoYouHaveUtrPage           => doYouHaveUtrCheckRoute
    case EnterNiNumberPage          =>
      ua =>
        controllers.ceaseTrading.routes.EnterNiNumberController
          .onPageLoad(ua.id, CheckMode) // TODO change routing while wiring
    case AgentDetailsPage           =>
      ua => controllers.ceaseTrading.routes.AgentDetailsController.onPageLoad(ua.id, CheckMode) // TODO
    case DoYouHavePreviousNamePage  => doYouHavePreviousNameCheckRoute
    case _                          => checkYourAnswersRoute
  }

  private def checkYourAnswersRoute(ua: UserAnswers): Call =
    controllers.ceaseTrading.routes.AreYouAnAgentController
      .onPageLoad(ua.id, CheckMode) // TODO: Change this to CYA Page once its built

  private def areYouAnAgentNormalRoute(ua: UserAnswers): Call =
    ua.get(AreYouAnAgentPage) match {
      case Some(true)  =>
        controllers.ceaseTrading.routes.AgentDetailsController
          .onPageLoad(ua.id, NormalMode)
      case Some(false) =>
        controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
          .onPageLoad(ua.id, NormalMode)
      case _           =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

  private def doYouHaveUtrNormalRoute(ua: UserAnswers): Call =
    ua.get(DoYouHaveUtrPage) match {
      case Some(true)  =>
        controllers.ceaseTrading.routes.EnterUTRController
          .onPageLoad(ua.id, NormalMode)
      case Some(false) =>
        controllers.ceaseTrading.routes.NameController
          .onPageLoad(ua.id, NormalMode)
      case _           =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

  private def doYouHavePreviousNameNormalRoute(ua: UserAnswers): Call =
    ua.get(DoYouHavePreviousNamePage) match {
      case Some(true)  =>
        controllers.ceaseTrading.routes.EnterPreviousNameController
          .onPageLoad(ua.id, NormalMode)
      case Some(false) =>
        controllers.ceaseTrading.routes.DateOfBirthController
          .onPageLoad(ua.id, NormalMode)
      case _           =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

  private def moveAddressNormalRoute(ua: UserAnswers): Call =
    ua.get(MoveAddressPage) match {
      case Some(moveDate) if !LocalDate.parse(moveDate.toString).isBefore(LocalDate.now().minusYears(3)) =>
        controllers.ceaseTrading.routes.AddressLookupController.start(AddressType.PreviousHome, ua.id)
      case Some(moveDate)                                                                                =>
        controllers.ceaseTrading.routes.ContactDetailsController
          .onPageLoad(ua.id, NormalMode)
      case _                                                                                             =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

  private def areYouAnAgentCheckRoute(ua: UserAnswers): Call =
    ua.get(AreYouAnAgentPage) match {
      case Some(true)  =>
        controllers.ceaseTrading.routes.AgentDetailsController
          .onPageLoad(ua.id, CheckMode)
      case Some(false) =>
        checkYourAnswersRoute(ua)
      case None        =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

  private def doYouHaveUtrCheckRoute(ua: UserAnswers): Call =
    ua.get(DoYouHaveUtrPage) match {
      case Some(true)  =>
        controllers.ceaseTrading.routes.DoYouHaveUtrController
          .onPageLoad(ua.id, CheckMode) // TODO: Change this to enter UTR page
      case Some(false) =>
        checkYourAnswersRoute(ua)
      case None        =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

  private def doYouHavePreviousNameCheckRoute(ua: UserAnswers): Call =
    ua.get(DoYouHavePreviousNamePage) match {
      case Some(true)  =>
        controllers.ceaseTrading.routes.DoYouHavePreviousNameController
          .onPageLoad(ua.id, CheckMode) // TODO: Enter Previous Name page
      case Some(false) =>
        checkYourAnswersRoute(ua)
      case None        =>
        controllers.ceaseTrading.routes.StartController.onPageLoad()
    }

}
