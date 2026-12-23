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
import forms.EnterUTRFormProvider
import models.{Mode, UserAnswers}
import navigation.CeaseTradingNavigator
import pages.EnterUTRPage
import pages.ceaseTrading.DoYouHaveUtrPage
import play.api.mvc.{Action, AnyContent, Result}
import repositories.SessionRepository
import views.html.ceaseTrading.EnterUTRView

import javax.inject.Inject
import scala.concurrent.Future

class EnterUTRController @Inject() (
  sessionRepository: SessionRepository,
  navigator: CeaseTradingNavigator,
  formProvider: EnterUTRFormProvider,
  val controllerComponents: AppControllerComponents,
  view: EnterUTRView
) extends AppController {

  private val form = formProvider()

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] = CeaseTradingDataAction(journeyId).async { // TODO
    implicit request =>
      whenUtr(request.userAnswers, mode) {
        val preparedForm = request.userAnswers.get(EnterUTRPage) match {
          case None        => form
          case Some(value) => form.fill(value)
        }

        Future.successful(Ok(view(preparedForm, journeyId, mode)))
      }
  }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] = CeaseTradingDataAction(journeyId).async {
    implicit request =>
      whenUtr(request.userAnswers, mode) {
        form
          .bindFromRequest()
          .fold(
            formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),
            value =>
              for
                updatedAnswers <- Future.fromTry(request.userAnswers.set(EnterUTRPage, value))
                _              <- sessionRepository.set(updatedAnswers)
              yield Redirect(navigator.nextPage(EnterUTRPage, mode, updatedAnswers))
          )
      }
  }

  private def whenUtr(ua: UserAnswers, mode: Mode)(
    block: => Future[Result]
  ): Future[Result] =
    if (ua.get(DoYouHaveUtrPage).contains(true)) block
    else
      Future.successful(
        Redirect(routes.DoYouHaveUtrController.onPageLoad(ua.id, mode))
      )
}
