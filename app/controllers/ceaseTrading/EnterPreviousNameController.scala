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
import forms.ceaseTrading.EnterPreviousNameFormProvider
import models.{Mode, UserAnswers}
import navigation.CeaseTradingNavigator
import pages.ceaseTrading.{DoYouHavePreviousNamePage, EnterPreviousNamePage}
import play.api.mvc.{Action, AnyContent, Result}
import repositories.SessionRepository
import views.html.ceaseTrading.EnterPreviousNameView

import javax.inject.Inject
import scala.concurrent.Future

class EnterPreviousNameController @Inject() (
  sessionRepository: SessionRepository,
  navigator: CeaseTradingNavigator,
  formProvider: EnterPreviousNameFormProvider,
  val controllerComponents: AppControllerComponents,
  view: EnterPreviousNameView
) extends AppController {

  private val form = formProvider()

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] = CeaseTradingDataAction(journeyId).async {
    implicit request =>
      whenPreviousName(request.userAnswers, mode) {
        val preparedForm = request.userAnswers.get(EnterPreviousNamePage) match {
          case None        => form
          case Some(value) => form.fill(value)
        }

        Future.successful(Ok(view(preparedForm, journeyId, mode)))
      }
  }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] = CeaseTradingDataAction(journeyId).async {
    implicit request =>
      whenPreviousName(request.userAnswers, mode) {
        form
          .bindFromRequest()
          .fold(
            formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),
            value =>
              for
                updatedAnswers <- Future.fromTry(request.userAnswers.set(EnterPreviousNamePage, value))
                _              <- sessionRepository.set(updatedAnswers)
              yield Redirect(navigator.nextPage(EnterPreviousNamePage, mode, updatedAnswers))
          )
      }
  }

  private def whenPreviousName(ua: UserAnswers, mode: Mode)(
    block: => Future[Result]
  ): Future[Result] =
    if (ua.get(DoYouHavePreviousNamePage).contains(true)) block
    else
      Future.successful(
        Redirect(routes.DoYouHavePreviousNameController.onPageLoad(ua.id, mode))
      )
}
