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

import controllers.{AppController, AppControllerComponents}
import forms.ceaseTrading.MoveAddressFormProvider
import models.Mode
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.MoveAddressPage
import play.api.Logging
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.ceaseTrading.MoveAddressView

import javax.inject.Inject
import scala.concurrent.Future

class MoveAddressController @Inject() (
  val controllerComponents: AppControllerComponents,
  formProvider: MoveAddressFormProvider,
  sessionRepository: SessionRepository,
  navigator: CeaseTradingNavigator,
  view: MoveAddressView
) extends AppController
    with Logging {

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId) { implicit request =>
      val form         = formProvider()
      val preparedForm = request.userAnswers.get(MoveAddressPage).fold(form)(form.fill)
      Ok(view(preparedForm, journeyId, mode))
    }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId).async { implicit request =>
      formProvider()
        .bindFromRequest()
        .fold(
          formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),
          moveAddressDate =>
            for {
              updatedAnswers <- Future.fromTry(request.userAnswers.set(MoveAddressPage, moveAddressDate))
              _              <- sessionRepository.set(updatedAnswers)
            } yield Redirect(navigator.nextPage(MoveAddressPage, mode, updatedAnswers))
        )
    }
}
