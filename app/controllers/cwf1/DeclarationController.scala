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
import models.IFormSubmissionError.UnexpectedStatus
import models.cwf1.submission.CWF1Submission
import models.errors.IFormsSubmissionException.IncompleteAnswersException
import models.{IFormSubmissionError, SubmissionConfirmation}
import play.api.Logging
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import services.cwf1.CWF1SubmissionService
import utils.ErrorReference
import views.html.SystemErrorView
import views.html.cwf1.DeclarationView

import javax.inject.Inject
import scala.concurrent.Future

class DeclarationController @Inject() (
  val controllerComponents: AppControllerComponents,
  formProvider: DeclarationFormProvider,
  submissionService: CWF1SubmissionService,
  repository: SessionRepository,
  view: DeclarationView,
  systemErrorView: SystemErrorView
) extends AppController
    with Logging {
  private val form = formProvider()

  def onPageLoad(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId).async { implicit request =>
    CWF1Submission
      .get(request.userAnswers, "", "")
      .fold(
        error =>
          Future.failed(
            IncompleteAnswersException(
              routes.CheckYourAnswersController.onPageLoad(journeyId).url,
              s"Failed to build CWF1 submission - $error"
            )
          ),
        _ => Future.successful(Ok(view(form, journeyId)))
      )
  }

  def onSubmit(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId).async { implicit request =>
    form
      .bindFromRequest()
      .fold(
        formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId))),
        declaration =>
          submissionService
            .submit(request.credentialId, request.affinityGroup, request.userAnswers, declaration)
            .flatMap {
              case Left(UnexpectedStatus(status, body)) if status < 500 =>
                val errorRef = ErrorReference.generate()
                logger.error(s"IForms returned client error: ref=$errorRef; status=$status; body=$body")
                Future.successful(InternalServerError(systemErrorView(Some(errorRef))))

              case Left(err) =>
                val errorRef = ErrorReference.generate()
                logger.error(s"IForms submission error: ref=$errorRef; err=$err")
                Future.successful(BadGateway(systemErrorView(Some(errorRef))))

              case Right(ack) =>
                val confirmation   = SubmissionConfirmation(ack.acknowledgementRef, ack.receivedTimestamp)
                val updatedAnswers = request.userAnswers.copy(confirmation = Some(confirmation))
                repository
                  .set(updatedAnswers)
                  .map(_ => Redirect(routes.ConfirmationController.onPageLoad(journeyId)))
            }
      )
  }
}
