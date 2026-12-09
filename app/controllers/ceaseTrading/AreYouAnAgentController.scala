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
import forms.ceaseTrading.AreYouAnAgentFormProvider
import models.Mode
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.AreYouAnAgentPage
import play.api.data.Form
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.ceaseTrading.AreYouAnAgentView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class AreYouAnAgentController @Inject() (
  sessionRepository: SessionRepository,
  navigator: CeaseTradingNavigator,
  formProvider: AreYouAnAgentFormProvider,
  val controllerComponents: AppControllerComponents,
  view: AreYouAnAgentView
)(implicit ec: ExecutionContext)
    extends AppController {

  private val form: Form[Boolean] = formProvider()

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId) { implicit request =>
      val preparedForm = request.userAnswers.get(AreYouAnAgentPage) match {
        case Some(value) => form.fill(value)
        case None        => form
      }

      Ok(view(preparedForm, journeyId, mode))
    }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId).async { implicit request =>
      form
        .bindFromRequest()
        .fold(
          formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),
          value =>
            Future
              .fromTry(request.userAnswers.set(AreYouAnAgentPage, value))
              .flatMap { updatedAnswers =>
                sessionRepository.set(updatedAnswers).map { _ =>
                  Redirect(navigator.nextPage(AreYouAnAgentPage, mode, updatedAnswers))
                }
              }
        )
    }
}
