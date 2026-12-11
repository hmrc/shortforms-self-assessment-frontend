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

package controllers.cwf1

import controllers.{AppController, AppControllerComponents}
import forms.cwf1.DeclarationFormProvider
import play.api.Logging
import play.api.mvc.{Action, AnyContent}
import viewmodels.checkAnswers.cwf1.CheckYourAnswersSummary
import utils.ErrorReference
import views.html.SystemErrorView
import views.html.cwf1.DeclarationView

import javax.inject.Inject
import scala.concurrent.Future

class DeclarationController @Inject() (
  val controllerComponents: AppControllerComponents,
  formProvider: DeclarationFormProvider,
  view: DeclarationView,
  systemErrorView: SystemErrorView
) extends AppController
    with Logging {

  val form = formProvider()

  def onPageLoad(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId) { implicit request =>
    if (CheckYourAnswersSummary.isComplete(request.userAnswers)) {
      Ok(view(form, journeyId))
    } else {
      Redirect(routes.MissingInformationController.onPageLoad(journeyId))
    }
  }

  def onSubmit(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId).async { implicit request =>
    if (CheckYourAnswersSummary.isComplete(request.userAnswers)) {
      form
        .bindFromRequest()
        .fold(
          formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId))),
          _ =>
            Future.successful(
              Redirect(controllers.cwf1.routes.DeclarationController.onPageLoad(journeyId))
            ) // TODO Route to this confirmation Page
        )
    } else {
      // The declaration page only loads for a complete journey, so the answers were changed in another session.
      val reference = ErrorReference.generate()
      logger.warn(
        s"[DeclarationController][onSubmit] reference=$reference CWF1 answers became incomplete before submission"
      )
      Future.successful(InternalServerError(systemErrorView(Some(reference))))
    }
  }
}
