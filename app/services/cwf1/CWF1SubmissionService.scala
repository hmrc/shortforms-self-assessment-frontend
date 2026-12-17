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

package services.cwf1

import com.google.inject.{Inject, Singleton}
import connectors.IFormSubmissionConnector
import models.cwf1.Declaration
import models.cwf1.submission.CWF1Submission
import models.errors.IFormsSubmissionException.IncompleteAnswersException
import models.{IFormAcknowledgement, IFormSubmissionError, UserAnswers}
import play.api.Logging
import services.IFormsPayloadBuilder
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.http.HeaderCarrier
import controllers.cwf1.routes

import java.time.{Clock, ZoneId}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

@Singleton
class CWF1SubmissionService @Inject() (
  clock: Clock,
  builder: IFormsPayloadBuilder,
  connector: IFormSubmissionConnector
)(using ExecutionContext)
    extends Logging {

  private val zone = ZoneId.systemDefault()

  def submit(credId: String, affinityGroup: AffinityGroup, userAnswers: UserAnswers, declaration: Declaration)(using
    hc: HeaderCarrier
  ): Future[Either[IFormSubmissionError, IFormAcknowledgement]] =
    val payloadBuildResult = for
      submission <- CWF1Submission
                      .get(userAnswers, declaration.fullName, declaration.capacity)
                      .fold(
                        error =>
                          val checkAnswersRoute = routes.CheckYourAnswersController.onPageLoad(userAnswers.id)
                          Failure(IncompleteAnswersException(checkAnswersRoute.url, error))
                        ,
                        submission => Success(submission)
                      )
      today       = clock.instant().atZone(zone).toLocalDate
      dataItems   = submission.toIFormsDataItems(today)
      sessionId  <- hc.sessionId
                      .map(sessionId => Success(sessionId.value))
                      .getOrElse(Failure(new IllegalStateException("Request has no session ID")))
      xml        <- builder.build(userAnswers.journeyType.toString, sessionId, credId, affinityGroup, dataItems)
    yield xml

    Future
      .fromTry(payloadBuildResult)
      .flatMap(connector.submit)
      .andThen { case Failure(ex) =>
        logger.error("Failed to submit CWF1ST to IForms", ex)
      }
}
