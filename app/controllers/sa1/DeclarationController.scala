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

package controllers.sa1

import controllers.{AppController, AppControllerComponents}
import forms.sa1.DeclarationFormProvider
import models.IFormSubmissionError.UnexpectedStatus
import models.SubmissionConfirmation
import models.errors.IFormsSubmissionException.IncompleteAnswersException
import models.requests.DataRequest
import models.sa1.SA1Submission
import play.api.Logging
import play.api.mvc.{Action, AnyContent, Result}
import repositories.SessionRepository
import services.sa1.{SA1SubmissionMapper, SA1SubmissionService}
import utils.ErrorReference
import viewmodels.checkAnswers.sa1.CheckYourAnswersSummary
import views.html.SystemErrorView
import views.html.sa1.DeclarationView

import javax.inject.Inject
import scala.concurrent.Future
import scala.util.control.NonFatal

class DeclarationController @Inject() (
  val controllerComponents: AppControllerComponents,
  sessionRepository: SessionRepository,
  formProvider: DeclarationFormProvider,
  submissionService: SA1SubmissionService,
  view: DeclarationView,
  systemErrorView: SystemErrorView
) extends AppController
    with Logging {

  private val form = formProvider()

  def onPageLoad(journeyId: String): Action[AnyContent] =
    SA1DataAction(journeyId).async { implicit request =>
      if (CheckYourAnswersSummary.isComplete(request.userAnswers)) {
        Future.successful(Ok(view(form, journeyId)))
      } else {
        Future.failed(incompleteAnswers(journeyId))
      }
    }

  def onSubmit(journeyId: String): Action[AnyContent] =
    SA1DataAction(journeyId).async { implicit request =>
      if (!CheckYourAnswersSummary.isComplete(request.userAnswers)) {
        Future.failed(incompleteAnswers(journeyId))
      } else {
        form
          .bindFromRequest()
          .fold(
            formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId))),
            declaration =>
              SA1SubmissionMapper.map(request.userAnswers, declaration) match

                case Left(error) =>
                  val reference = ErrorReference.generate()
                  logger.error(
                    s"[DeclarationController][submitSA1] reference=$reference Unable to build SA1 submission: $error"
                  )
                  Future.successful(InternalServerError(systemErrorView(None)))

                case Right(submission) => submitSA1(journeyId, submission)
          )
      }
    }

  private def incompleteAnswers(journeyId: String): IncompleteAnswersException =
    IncompleteAnswersException(
      routes.CheckYourAnswersController.onPageLoad(journeyId).url,
      "SA1 answers are incomplete"
    )

  private def submitSA1(journeyId: String, submission: SA1Submission)(using
    request: DataRequest[?]
  ): Future[Result] =
    submissionService
      .submit(submission, request.credentialId, request.affinityGroup)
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
          val confirmation = SubmissionConfirmation(ack.acknowledgementRef, ack.receivedTimestamp)
          sessionRepository
            .set(request.userAnswers.copy(confirmation = Some(confirmation)))
            .map(_ => Redirect(routes.ConfirmationController.onPageLoad(journeyId)))
      }
      .recover { case NonFatal(e) =>
        val reference = ErrorReference.generate()
        logger.error(s"[DeclarationController][submitSA1] reference=$reference SA1 submission failed", e)
        InternalServerError(systemErrorView(Some(reference)))
      }
}
