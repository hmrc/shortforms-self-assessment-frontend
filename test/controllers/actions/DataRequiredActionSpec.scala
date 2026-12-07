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

package controllers.actions

import base.SpecBase
import handlers.ErrorHandler
import models.JourneyType.SA1
import models.requests.{DataRequest, IdentifierRequest}
import models.{SubmissionConfirmation, UserAnswers}
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import play.api.i18n.Messages
import play.api.libs.json.Json
import play.api.mvc.Results.{NotFound, Ok}
import play.api.mvc.{ActionRefiner, Request, RequestHeader}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.ResubmissionErrorView

import java.time.Instant
import scala.concurrent.Future
import uk.gov.hmrc.auth.core.AffinityGroup

class DataRequiredActionSpec extends SpecBase with MockitoSugar {

  private val journeyId = "test-journey-id"
  private val userId    = "test-user-id"
  private val nino      = Some("NM772208B")

  private val userAnswers = UserAnswers(
    id = journeyId,
    userId = userId,
    journeyType = SA1,
    data = Json.obj("foo" -> "bar"),
    lastUpdated = Instant.parse("2026-10-12T10:00:00Z")
  )

  private val identifierRequest =
    IdentifierRequest(FakeRequest(), userId, nino, "test-credential-id", AffinityGroup.Individual)

  "DataRequiredActionImpl" - {

    "must provide DataRequest when the journey exists for the user" in new Setup {
      when(repository.get(eqTo(journeyId), eqTo(userId), eqTo(SA1)))
        .thenReturn(Future.successful(Some(userAnswers)))

      private val result = actionUnderTest.invokeBlock(
        identifierRequest,
        request => Future.successful(Ok(request.userAnswers.id))
      )

      status(result) mustEqual OK
      contentAsString(result) mustEqual journeyId

      verify(repository).get(journeyId, userId, SA1)
    }

    "must return Not Found when the journey does not exist" in new Setup {
      when(repository.get(eqTo(journeyId), eqTo(userId), eqTo(SA1)))
        .thenReturn(Future.successful(None))

      private val result = actionUnderTest.invokeBlock(
        identifierRequest,
        _ => Future.successful(Ok)
      )

      status(result) mustEqual NOT_FOUND
      contentAsString(result) mustEqual mockErrorContent

      verify(repository).get(journeyId, userId, SA1)
    }

    "must return Gone with Resubmission Error page when confirmation exists in session" in new Setup {
      when(repository.get(eqTo(journeyId), eqTo(userId), eqTo(SA1)))
        .thenReturn(
          Future.successful(
            Some(
              userAnswers.copy(
                confirmation = Some(
                  SubmissionConfirmation(
                    acknowledgementRef = "1234567890",
                    receivedTimestamp = Instant.parse("2026-10-12T10:00:00Z")
                  )
                )
              )
            )
          )
        )

      private val result = actionUnderTest.invokeBlock(
        identifierRequest,
        request => Future.successful(Ok(request.userAnswers.id))
      )

      status(result) mustEqual GONE
      contentAsString(result) mustEqual mockResubmissionErrorContent

      verify(repository).get(journeyId, userId, SA1)
    }

    "must provide DataRequest when confirmation does not exists in session" in new Setup {
      when(repository.get(eqTo(journeyId), eqTo(userId), eqTo(SA1)))
        .thenReturn(
          Future.successful(
            Some(
              userAnswers.copy(
                confirmation = None
              )
            )
          )
        )

      private val result = actionUnderTest.invokeBlock(
        identifierRequest,
        request => Future.successful(Ok(request.userAnswers.id))
      )

      status(result) mustEqual OK
      contentAsString(result) mustEqual journeyId

      verify(repository).get(journeyId, userId, SA1)
    }

  }

  private class Setup {
    protected val repository: SessionRepository = mock

    private val mockErrorHandler: ErrorHandler                   = mock
    protected val mockErrorContent                               = "Error"
    private val mockResubmissionErrorView: ResubmissionErrorView = mock[ResubmissionErrorView]
    protected val mockResubmissionErrorContent                   = "Already submitted"

    when(mockResubmissionErrorView.apply(any)(any[Request[?]], any[Messages])) thenReturn Html(
      mockResubmissionErrorContent
    )
    when(mockErrorHandler.onClientError(any[RequestHeader], eqTo(NOT_FOUND), any[String])) thenReturn Future.successful(
      NotFound(Html(mockErrorContent))
    )

    protected val actionUnderTest: ActionRefiner[IdentifierRequest, DataRequest] =
      new DataRequiredActionImpl(repository, mockErrorHandler, mockResubmissionErrorView, stubMessagesApi())
        .apply(journeyId, SA1)
  }
}
