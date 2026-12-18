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

package handlers

import models.errors.IFormsSubmissionException.{IncompleteAnswersException, PayloadValidationException}
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{RequestHeader, Result, Results}
import play.twirl.api.Html
import uk.gov.hmrc.play.bootstrap.frontend.http.FrontendErrorHandler
import utils.ErrorReference
import views.html.*

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ErrorHandler @Inject() (
  val messagesApi: MessagesApi,
  view: ErrorTemplate,
  pageNotFoundView: PageNotFoundView,
  startAgainView: JourneyRecoveryStartAgainView,
  missingInformationView: MissingInformationView,
  systemErrorView: SystemErrorView
)(override implicit val ec: ExecutionContext)
    extends FrontendErrorHandler
    with Results
    with I18nSupport
    with Logging {

  override def onServerError(request: RequestHeader, exception: Throwable): Future[Result] = {
    given RequestHeader = request
    exception match

      case IncompleteAnswersException(checkAnswersUrl, _) =>
        Future.successful(InternalServerError(missingInformationView(checkAnswersUrl)))

      case PayloadValidationException(_) =>
        val errorRef = ErrorReference.generate()
        logger.error(s"IForms payload validation failed: ref=$errorRef")
        Future.successful(InternalServerError(systemErrorView(Some(errorRef))))

      case _ => super.onServerError(request, exception)
  }

  override def standardErrorTemplate(pageTitle: String, heading: String, message: String)(implicit
    rh: RequestHeader
  ): Future[Html] =
    Future.successful(view(pageTitle, heading, message))

  override def notFoundTemplate(implicit
    rh: RequestHeader
  ): Future[Html] =
    Future.successful(pageNotFoundView())

  override def internalServerErrorTemplate(implicit
    rh: RequestHeader
  ): Future[Html] =
    Future.successful(startAgainView())
}
