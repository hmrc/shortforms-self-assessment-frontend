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
import controllers.actions.*
import forms.ceaseTrading.EnterNiNumberFormProvider
import models.Mode
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.EnterNiNumberPage
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.ceaseTrading.EnterNiNumberView

import javax.inject.Inject
import scala.concurrent.Future

class EnterNiNumberController @Inject()(
                                         val controllerComponents: AppControllerComponents,
                                         sessionRepository: SessionRepository,
                                         formProvider: EnterNiNumberFormProvider,
                                         navigator: CeaseTradingNavigator,
                                         view: EnterNiNumberView
                                       ) extends AppController {

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId) { implicit request =>
      val form = formProvider(request.nino)

      val preparedForm = request.userAnswers
        .get(EnterNiNumberPage)
        .fold(form)(form.fill)

      Ok(view(preparedForm, journeyId, mode))
    }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId).async { implicit request =>
      formProvider(request.nino)
        .bindFromRequest()
        .fold(
          formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),
          value =>
            for
              updatedAnswers <- Future.fromTry(request.userAnswers.set(EnterNiNumberPage, value))
              _              <- sessionRepository.set(updatedAnswers)
            yield Redirect(navigator.nextPage(EnterNiNumberPage, mode, updatedAnswers))
        )
    }
}
