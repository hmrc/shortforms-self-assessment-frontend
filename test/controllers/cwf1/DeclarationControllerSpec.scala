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

import base.{Cwf1UserAnswersFixtures, SpecBase}
import ch.qos.logback.classic.Level
import controllers.MockAppControllerComponents
import forms.cwf1.DeclarationFormProvider
import models.IFormSubmissionError.{MalformedResponse, NoResponse, UnexpectedStatus}
import models.cwf1.Declaration
import models.errors.IFormsSubmissionException.IncompleteAnswersException
import models.{IFormAcknowledgement, SubmissionConfirmation, UserAnswers}
import org.scalatest.LoneElement
import org.scalatest.prop.TableDrivenPropertyChecks
import org.scalatestplus.mockito.MockitoSugar
import pages.EnterUTRPage
import pages.cwf1.HaveYouRegisteredForSelfAssessmentPage
import play.api.Logger
import play.api.data.{Form, FormError}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import services.cwf1.CWF1SubmissionService
import uk.gov.hmrc.play.bootstrap.tools.LogCapturing
import views.html.SystemErrorView
import views.html.cwf1.DeclarationView

import java.time.Instant
import scala.concurrent.Future

class DeclarationControllerSpec
    extends SpecBase
    with MockitoSugar
    with LogCapturing
    with LoneElement
    with TableDrivenPropertyChecks {
  import org.mockito.ArgumentCaptor
  import org.mockito.ArgumentMatchers.{any, eq as eqTo}
  import org.mockito.Mockito.{never, verify, when}

  private val logger = Logger(classOf[DeclarationController])

  private val iFormsErrorScenarios = Table(
    "Given IForms Error"                                  -> "Expected Error Status",
    UnexpectedStatus(400, "Bad Request")                  -> INTERNAL_SERVER_ERROR,
    UnexpectedStatus(500, "Internal Server Error")        -> BAD_GATEWAY,
    NoResponse(new RuntimeException("Connection closed")) -> BAD_GATEWAY,
    MalformedResponse("Missing AcknowledgementReference") -> BAD_GATEWAY
  )

  "Declaration Controller must" - {

    "return OK and the correct view for a GET" in new Setup {
      private val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent
    }

    "fail with the check answers link when a follow-up is incomplete on page load" in new Setup(
      Cwf1UserAnswersFixtures
        .completeAnswers(userAnswersId, testUserId)
        .update(HaveYouRegisteredForSelfAssessmentPage, true)
    ) {
      private val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      result.failed.futureValue mustBe IncompleteAnswersException(
        routes.CheckYourAnswersController.onPageLoad(userAnswersId).url,
        s"Failed to build CWF1 submission - Missing field <$EnterUTRPage>"
      )
    }

    "propagate incomplete answers from the submission service without saving confirmation" in new Setup(
      emptyUserAnswers
    ) {
      private val error = IncompleteAnswersException(
        routes.CheckYourAnswersController.onPageLoad(userAnswersId).url,
        "Missing field <enterNiNumber>"
      )
      when(mockService.submit(any, any, any, any)(using any)) thenReturn Future.failed(error)

      private val request = FakeRequest().withFormUrlEncodedBody(("fullName", "scott"), ("capacity", "agent"))
      private val result  = controllerUnderTest.onSubmit(userAnswersId)(request)

      result.failed.futureValue mustBe error
      verify(mockService).submit(any, any, any, any)(using any)
      verify(mockRepository, never()).set(any)
    }

    "store confirmation and redirect to the next page when valid data is submitted" in new Setup {
      private val confirmation    = SubmissionConfirmation("ack", Instant parse "1970-01-01T00:00:00.000Z")
      private val acknowledgement =
        IFormAcknowledgement(confirmation.acknowledgementRef, confirmation.receivedTimestamp)

      when(mockService.submit(any, any, any, any)(using any)) thenReturn
        Future.successful(Right(acknowledgement))
      when(mockRepository.set(any)) thenReturn Future.successful(true)

      private val request =
        FakeRequest()
          .withFormUrlEncodedBody(("fullName", "scott"), ("capacity", "agent"))

      private val result = controllerUnderTest.onSubmit(userAnswersId)(request)

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual controllers.cwf1.routes.ConfirmationController
        .onPageLoad(userAnswersId)
        .url

      private val captor = ArgumentCaptor forClass classOf[UserAnswers]
      verify(mockRepository).set(captor.capture())
      captor.getValue.confirmation.value mustBe confirmation
    }

    "return a Bad Request and errors when invalid data is submitted" in new Setup {
      private val request =
        FakeRequest()
          .withFormUrlEncodedBody(("value", "invalid value"))

      private val result = controllerUnderTest.onSubmit(userAnswersId)(request)
      status(result) mustEqual BAD_REQUEST
      contentAsString(result) mustEqual "DeclarationView"

      private val formCaptor = ArgumentCaptor.forClass(classOf[Form[Declaration]])

      verify(mockView).apply(
        formCaptor.capture(),
        eqTo(userAnswersId)
      )(any(), any())

      formCaptor.getValue.errors must contain(
        FormError(
          "fullName",
          "cwf1.declaration.error.fullName.required"
        )
      )
    }

    "log an error and return expected response on iForms submission error" in forAll(iFormsErrorScenarios) {
      (iFormsError, expectedStatus) =>
        withCaptureOfLoggingFrom(logger) { logs =>
          new Setup {
            when(mockService.submit(any, any, any, any)(using any)) thenReturn
              Future.successful(Left(iFormsError))

            private val request = FakeRequest().withFormUrlEncodedBody(
              "fullName" -> "scott",
              "capacity" -> "agent"
            )

            private val result = controllerUnderTest.onSubmit(userAnswersId)(request)
            status(result) mustBe expectedStatus
            contentAsString(result) mustBe mockSystemErrorContent
            logs.loneElement.getLevel mustBe Level.ERROR
          }
        }
    }
  }

  private class Setup(
    val userAnswers: UserAnswers = Cwf1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)
  ) {
    protected val mockService: CWF1SubmissionService = mock
    protected val mockRepository: SessionRepository  = mock

    protected val mockView: DeclarationView = mock
    protected val mockContent               = "DeclarationView"
    when(mockView(any(), any())(any(), any())) thenReturn Html(mockContent)

    protected val mockSystemErrorView: SystemErrorView = mock
    val mockSystemErrorContent                         = "SystemError"
    when(mockSystemErrorView(any)(any, any)) thenReturn Html(mockSystemErrorContent)

    private val formProvider = new DeclarationFormProvider()

    protected lazy val controllerUnderTest = new DeclarationController(
      new MockAppControllerComponents(userAnswers),
      formProvider,
      mockService,
      mockRepository,
      mockView,
      mockSystemErrorView
    )
  }
}
