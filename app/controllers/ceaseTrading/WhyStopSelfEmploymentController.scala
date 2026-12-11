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
import forms.ceaseTrading.WhyStopSelfEmploymentFormProvider
import models.Mode
import models.ceaseTrading.WhyStopSelfEmployment
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.WhyStopSelfEmploymentPage
import play.api.data.Form
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.ceaseTrading.WhyStopSelfEmploymentView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class WhyStopSelfEmploymentController @Inject() (
  sessionRepository: SessionRepository,
  navigator: CeaseTradingNavigator,
  formProvider: WhyStopSelfEmploymentFormProvider,
  val controllerComponents: AppControllerComponents,
  view: WhyStopSelfEmploymentView
)(implicit ec: ExecutionContext)
    extends AppController {

  private val form: Form[WhyStopSelfEmployment] = formProvider()

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] =
    CeaseTradingDataAction(journeyId) { implicit request =>
      val preparedForm = request.userAnswers.get(WhyStopSelfEmploymentPage) match {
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
              .fromTry(request.userAnswers.set(WhyStopSelfEmploymentPage, value))
              .flatMap { updatedAnswers =>
                sessionRepository.set(updatedAnswers).map { _ =>
                  Redirect(navigator.nextPage(WhyStopSelfEmploymentPage, mode, updatedAnswers))
                }
              }
        )
    }
}
