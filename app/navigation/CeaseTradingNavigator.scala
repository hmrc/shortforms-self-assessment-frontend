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
import pages.*
import pages.ceaseTrading.*
import play.api.mvc.Call

import java.time.LocalDate
import javax.inject.{Inject, Singleton}

@Singleton
class CeaseTradingNavigator @Inject() () extends Navigator {

  protected val normalRoutes: Page => UserAnswers => Call = {
    case AreYouAnAgentPage          =>
      ua =>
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
    case WhyStopSelfEmploymentPage  =>
      ua =>
        controllers.ceaseTrading.routes.SelfEmploymentStopDateController
          .onPageLoad(ua.id, NormalMode)
    case SelfEmploymentStopDatePage =>
      ua =>
        controllers.ceaseTrading.routes.SelfEmploymentStopDateController
          .onPageLoad(ua.id, NormalMode) // TODO changes for routing as per wiring ticket
    case DoYouHaveUtrPage           =>
      ua =>
        ua.get(DoYouHaveUtrPage) match {
          case Some(true)  =>
            controllers.ceaseTrading.routes.DoYouHaveUtrController // TODO: Enter UTR page
              .onPageLoad(ua.id, NormalMode)
          case Some(false) =>
            controllers.ceaseTrading.routes.NameController
              .onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
    case NamePage                   =>
      ua =>
        controllers.ceaseTrading.routes.NameController
          .onPageLoad(ua.id, NormalMode) // TODO: Change to Do you have a previous name page
    case EnterNiNumberPage          =>
      ua =>
        controllers.ceaseTrading.routes.DoYouHaveUtrController
          .onPageLoad(ua.id, NormalMode)
    case AgentDetailsPage           =>
      ua => controllers.ceaseTrading.routes.AgentDetailsController.onPageLoad(ua.id, NormalMode) // TODO
    case TradePage                  =>
      ua =>
        controllers.ceaseTrading.routes.TradeController
          .onPageLoad(ua.id, NormalMode) // TODO: Change this to ni number page once its built
    case ContactDetailsPage         =>
      ua =>
        controllers.ceaseTrading.routes.ContactDetailsController
          .onPageLoad(ua.id, NormalMode) // TODO: change to CYA page once its built
    case AgentAddressPage           =>
      ua =>
        controllers.ceaseTrading.routes.AreYouAnAgentController
          .onPageLoad(ua.id, NormalMode) // TODO: Change this to why stopping self-employment
    case HomeAddressPage            =>
      ua =>
        controllers.ceaseTrading.routes.AreYouAnAgentController
          .onPageLoad(ua.id, NormalMode) // TODO: Change this to when did you move to home address
    case PreviousHomeAddressPage    =>
      ua =>
        controllers.ceaseTrading.routes.AreYouAnAgentController
          .onPageLoad(ua.id, NormalMode) // TODO: Change this to contact details
    case EnterUTRPage               =>
      ua => controllers.ceaseTrading.routes.EnterUTRController.onPageLoad(ua.id, NormalMode) // TODO
    case DoYouHavePreviousNamePage  =>
      ua =>
        ua.get(DoYouHavePreviousNamePage) match {
          case Some(true)  =>
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController // TODO: Enter Previous Name page
              .onPageLoad(ua.id, NormalMode)
          case Some(false) =>
            controllers.ceaseTrading.routes.DoYouHavePreviousNameController // TODO: Enter DOB Name page
              .onPageLoad(ua.id, NormalMode)
          case _           =>
            controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
    case EnterPreviousNamePage      =>
      ua => controllers.ceaseTrading.routes.EnterPreviousNameController.onPageLoad(ua.id, NormalMode) // TODO dob page
    case MoveAddressPage            =>
      ua =>
        ua.get(MoveAddressPage) match {
          case Some(moveDate) if !LocalDate.parse(moveDate.toString).isBefore(LocalDate.now().minusYears(3)) =>
            controllers.ceaseTrading.routes.MoveAddressController
              .onPageLoad(ua.id, NormalMode) // TODO Previous address page
          case Some(moveDate)                                                                                =>
            controllers.ceaseTrading.routes.MoveAddressController // TODO contact details page
              .onPageLoad(ua.id, NormalMode)
          case _                                                                                             =>
            controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
    case DateOfBirthPage            =>
      ua => controllers.ceaseTrading.routes.DateOfBirthController.onPageLoad(ua.id, NormalMode) // TODO home address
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
