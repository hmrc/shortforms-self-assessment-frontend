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

package services.sa1

import connectors.{IFormAcknowledgement, IFormSubmissionConnector, IFormSubmissionError}
import models.sa1.{SA1Submission, Submitter}
import uk.gov.hmrc.auth.core.authorise.EmptyPredicate
import uk.gov.hmrc.auth.core.retrieve.v2.Retrievals
import uk.gov.hmrc.auth.core.retrieve.~
import uk.gov.hmrc.auth.core.AuthConnector
import uk.gov.hmrc.http.HeaderCarrier

import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

enum SA1SubmissionError {
  case GenerationFailed(reason: String)
  case IFormsFailed(error: IFormSubmissionError)
}

@Singleton
class SA1SubmissionService @Inject() (
  authConnector: AuthConnector,
  iFormSubmissionConnector: IFormSubmissionConnector
)(implicit ec: ExecutionContext) {

  private val SubmissionZone = ZoneId.of("Europe/London")

  def submit(submission: SA1Submission)(implicit
    hc: HeaderCarrier
  ): Future[Either[SA1SubmissionError, IFormAcknowledgement]] =
    lookupSubmitter().flatMap { submitter =>
      SA1XmlGenerator.generate(submission, submitter, ZonedDateTime.now(SubmissionZone)) match {
        case Left(reason) => Future.successful(Left(SA1SubmissionError.GenerationFailed(reason)))
        case Right(xml)   =>
          iFormSubmissionConnector.submit(xml).map(_.left.map(SA1SubmissionError.IFormsFailed(_)))
      }
    }

  private def lookupSubmitter()(implicit hc: HeaderCarrier): Future[Submitter] =
    hc.sessionId match {
      case None            => Future.failed(new IllegalStateException("No session ID available for SA1 submission"))
      case Some(sessionId) =>
        authConnector
          .authorise(EmptyPredicate, Retrievals.credentials and Retrievals.affinityGroup)
          .flatMap {
            case Some(credentials) ~ affinityGroup =>
              Future.successful(
                Submitter(credentials.providerId, sessionId.value, affinityGroup.map(_.toString))
              )
            case None ~ _                          =>
              Future.failed(new IllegalStateException("No credentials available for SA1 submission"))
          }
    }
}
