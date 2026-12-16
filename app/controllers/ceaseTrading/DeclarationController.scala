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
import forms.ceaseTrading.DeclarationFormProvider
import pages.ceaseTrading.DeclarationPage
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.ceaseTrading.DeclarationView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class DeclarationController @Inject() (
  val controllerComponents: AppControllerComponents,
  sessionRepository: SessionRepository,
  formProvider: DeclarationFormProvider,
  view: DeclarationView
)(implicit ec: ExecutionContext)
    extends AppController {

  val form = formProvider()

  def onPageLoad(journeyId: String): Action[AnyContent] = CeaseTradingDataAction(journeyId) { implicit request =>
    Ok(view(form, journeyId))
  }

  def onSubmit(journeyId: String): Action[AnyContent] = CeaseTradingDataAction(journeyId).async { implicit request =>
    form
      .bindFromRequest()
      .fold(
        formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId))),
        value =>
          for {
            updatedAnswers <- Future.fromTry(request.userAnswers.set(DeclarationPage, value))
            _              <- sessionRepository.set(updatedAnswers)
          } yield Redirect(
            controllers.ceaseTrading.routes.DeclarationController.onPageLoad(journeyId)
          ) // TODO: Submission & Confirmation page
      )
  }
}
