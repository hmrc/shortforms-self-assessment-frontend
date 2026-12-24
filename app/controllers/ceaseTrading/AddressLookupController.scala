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

package controllers.ceaseTrading

import config.AddressLookupConfiguration
import connectors.AddressLookupConnector
import controllers.{AppController, AppControllerComponents}
import models.address.ConfirmedAddress
import models.ceaseTrading.AddressType
import models.{CheckMode, Mode, NormalMode, UserAnswers}
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.{AreYouAnAgentPage, MoveAddressPage}
import pages.{AgentAddressPage, HomeAddressPage, PreviousHomeAddressPage, QuestionPage}
import play.api.Logging
import play.api.mvc.{Action, AnyContent, Call, Result}
import repositories.SessionRepository

import java.time.LocalDate
import javax.inject.Inject
import scala.concurrent.Future
import scala.util.Failure

class AddressLookupController @Inject() (
  val controllerComponents: AppControllerComponents,
  connector: AddressLookupConnector,
  configuration: AddressLookupConfiguration,
  sessionRepository: SessionRepository,
  navigator: CeaseTradingNavigator
) extends AppController
    with Logging {

  private val landingPage: Call = routes.StartController.onPageLoad()

  def start(addressType: AddressType, journeyId: String): Action[AnyContent] =
    initialise(addressType, journeyId, routes.AddressLookupController.callback(addressType, journeyId), NormalMode)

  def change(addressType: AddressType, journeyId: String): Action[AnyContent] =
    initialise(addressType, journeyId, routes.AddressLookupController.callbackChange(addressType, journeyId), CheckMode)

  private def initialise(addressType: AddressType, journeyId: String, callback: Call, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId).async { implicit request =>
      whenApplicable(addressType, request.userAnswers, mode) {
        connector
          .initialise(configuration(callback, landingPage, addressType.messagePrefix))
          .map(Redirect(_))
          .andThen { case Failure(ex) =>
            logger.error(s"Failed to initialise the CeaseTrading $addressType address lookup journey", ex)
          }
      }
    }

  def callback(addressType: AddressType, journeyId: String, id: String): Action[AnyContent] =
    saveAddress(addressType, journeyId, id, NormalMode)

  def callbackChange(addressType: AddressType, journeyId: String, id: String): Action[AnyContent] =
    saveAddress(addressType, journeyId, id, CheckMode)

  private def saveAddress(addressType: AddressType, journeyId: String, id: String, mode: Mode) =
    CeaseTradingDataAction(journeyId).async { implicit request =>
      whenApplicable(addressType, request.userAnswers, mode) {
        val page = addressPage(addressType)
        (for {
          address        <- if (id.trim.nonEmpty) connector.getAddress(id)
                            else Future.failed(new IllegalArgumentException("ALF callback is missing its address ID"))
          updatedAnswers <- Future.fromTry(request.userAnswers.set(page, address))
          _              <- sessionRepository.set(updatedAnswers)
        } yield Redirect(navigator.nextPage(page, mode, updatedAnswers))).andThen { case Failure(ex) =>
          logger.error(s"Failed to retrieve or save the confirmed CeaseTrading $addressType address", ex)
        }
      }
    }

  private def addressPage(addressType: AddressType): QuestionPage[ConfirmedAddress] =
    addressType match {
      case AddressType.Agent        => AgentAddressPage
      case AddressType.Home         => HomeAddressPage
      case AddressType.PreviousHome => PreviousHomeAddressPage
    }

  private def whenApplicable(addressType: AddressType, ua: UserAnswers, mode: Mode)(
    block: => Future[Result]
  ): Future[Result] = {
    val isAgent = ua.get(AreYouAnAgentPage).contains(true)

    val needsPreviousAddress = ua.get(MoveAddressPage).exists { moveDate =>
      !moveDate.isBefore(LocalDate.now().minusYears(3))
    }

    val redirectTo: Option[Call] = addressType match {
      case AddressType.Agent if !isAgent                     =>
        Some(routes.AreYouAnAgentController.onPageLoad(ua.id, mode))
      case AddressType.PreviousHome if !needsPreviousAddress =>
        Some(routes.MoveAddressController.onPageLoad(ua.id, mode))
      case _                                                 => None
    }

    redirectTo.fold(block)(call => Future.successful(Redirect(call)))
  }
}
