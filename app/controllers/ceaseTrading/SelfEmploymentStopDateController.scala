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
import forms.ceaseTrading.SelfEmploymentStopDateFormProvider
import models.Mode
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.SelfEmploymentStopDatePage
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.ceaseTrading.SelfEmploymentStopDateView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class SelfEmploymentStopDateController @Inject()(
                                        val controllerComponents: AppControllerComponents,
                                        sessionRepository: SessionRepository,
                                        navigator: CeaseTradingNavigator,                                    
                                        formProvider: SelfEmploymentStopDateFormProvider,
                                        view: SelfEmploymentStopDateView
                                      )(implicit ec: ExecutionContext) extends AppController {

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] = CeaseTradingDataAction(journeyId) {
    implicit request =>

      val form = formProvider()

      val preparedForm = request.userAnswers.get(SelfEmploymentStopDatePage) match {
        case None => form
        case Some(value) => form.fill(value)
      }

      Ok(view(preparedForm, journeyId, mode))
  }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] = CeaseTradingDataAction(journeyId).async {
    implicit request =>

      val form = formProvider()

      form.bindFromRequest().fold(
        formWithErrors =>
          Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),

        value =>
          for {
            updatedAnswers <- Future.fromTry(request.userAnswers.set(SelfEmploymentStopDatePage, value))
            _              <- sessionRepository.set(updatedAnswers)
          } yield Redirect(navigator.nextPage(SelfEmploymentStopDatePage, mode, updatedAnswers))
      )
  }
}
