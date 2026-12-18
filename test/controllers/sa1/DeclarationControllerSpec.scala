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

import base.{SA1UserAnswersFixtures, SpecBase}
import controllers.MockAppControllerComponents
import forms.sa1.DeclarationFormProvider
import models.errors.IFormsSubmissionException.IncompleteAnswersException
import models.sa1.SA1Submission
import models.{IFormAcknowledgement, IFormSubmissionError, SubmissionConfirmation, UserAnswers}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, anyString}
import org.mockito.Mockito.*
import pages.sa1.AddPreviousLastNamePage
import play.api.data.Form
import play.api.i18n.Messages
import play.api.mvc.Request
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import services.sa1.SA1SubmissionService
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.http.HeaderCarrier
import views.html.SystemErrorView
import views.html.sa1.DeclarationView

import java.time.Instant
import scala.concurrent.Future

class DeclarationControllerSpec extends SpecBase {
  "DeclarationController" - {

    "must show the page" in new Setup {
      override protected val userAnswers: UserAnswers =
        SA1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe OK
      contentAsString(result) mustBe "Declaration view"
    }

    "must fail with the check answers link when a follow-up is incomplete on page load" in new Setup {
      override protected val userAnswers: UserAnswers =
        SA1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId).update(AddPreviousLastNamePage, true)

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      result.failed.futureValue mustBe IncompleteAnswersException(
        routes.CheckYourAnswersController.onPageLoad(userAnswersId).url,
        "Failed to build SA1 submission - Missing answer: PreviousLastNamePage"
      )
    }

    "must show errors and not save a name longer than 100 characters" in new Setup {
      private val request = FakeRequest().withFormUrlEncodedBody("value" -> "A" * 101)
      private val result  = controller.onSubmit(userAnswersId)(request)

      status(result) mustBe BAD_REQUEST
      capturedForm().errors.map(_.message) mustBe Seq("sa1.declaration.name.error.length")
      verify(sessionRepository, never()).set(any[UserAnswers])
      verify(submissionService, never()).submit(any[SA1Submission], anyString(), any[AffinityGroup])(any[HeaderCarrier])
    }

    "must save the declaration, submit the SA1 payload and redirect to the confirmation page with the saved acknowledgement" in new Setup {
      private val request = FakeRequest().withFormUrlEncodedBody("value" -> "Jane Doe")
      private val result  = controller.onSubmit(userAnswersId)(request)

      status(result) mustBe SEE_OTHER
      redirectLocation(result).value mustBe routes.ConfirmationController.onPageLoad(userAnswersId).url

      private val savedAnswers = ArgumentCaptor.forClass(classOf[UserAnswers])
      verify(sessionRepository).set(savedAnswers.capture())
      savedAnswers.getValue.confirmation mustBe Some(
        SubmissionConfirmation("ack-123", Instant.parse("2026-11-13T14:18:34.301Z"))
      )

      verify(submissionService).submit(any[SA1Submission], anyString(), any[AffinityGroup])(any[HeaderCarrier])
    }

    "must accept an empty name because the declaration name is optional" in new Setup {
      private val request = FakeRequest().withFormUrlEncodedBody("value" -> "")
      private val result  = controller.onSubmit(userAnswersId)(request)

      status(result) mustBe SEE_OTHER
      redirectLocation(result).value mustBe routes.ConfirmationController.onPageLoad(userAnswersId).url

      private val savedAnswers = ArgumentCaptor.forClass(classOf[UserAnswers])
      verify(sessionRepository).set(savedAnswers.capture())
    }

    "must show the system error page with a reference and return 500 when the SA1 XML cannot be generated" in new Setup {
      when(submissionService.submit(any[SA1Submission], anyString(), any[AffinityGroup])(any)) thenReturn
        Future.failed(new RuntimeException("XML did not match schema"))

      private val result =
        controller.onSubmit(userAnswersId)(FakeRequest().withFormUrlEncodedBody("value" -> "Jane Doe"))

      status(result) mustBe INTERNAL_SERVER_ERROR
      contentAsString(result) mustBe "System error view"
      systemErrorReference() must fullyMatch regex "[A-Z0-9]{16}"
    }

    "must show the system error page with a reference and return 500 when iForms returns a client error" in new Setup {
      when(submissionService.submit(any[SA1Submission], anyString(), any[AffinityGroup])(any[HeaderCarrier]))
        .thenReturn(
          Future.successful(
            Left(IFormSubmissionError.UnexpectedStatus(422, "rejected"))
          )
        )

      private val result =
        controller.onSubmit(userAnswersId)(FakeRequest().withFormUrlEncodedBody("value" -> "Jane Doe"))

      status(result) mustBe INTERNAL_SERVER_ERROR
      contentAsString(result) mustBe "System error view"
      systemErrorReference() must fullyMatch regex "[A-Z0-9]{16}"
    }

    "must show the system error page with a reference and return 502 when iForms returns a server error" in new Setup {
      when(submissionService.submit(any[SA1Submission], anyString(), any[AffinityGroup])(any[HeaderCarrier]))
        .thenReturn(
          Future.successful(
            Left(IFormSubmissionError.UnexpectedStatus(500, "Internal Server Error"))
          )
        )

      private val result =
        controller.onSubmit(userAnswersId)(FakeRequest().withFormUrlEncodedBody("value" -> "Jane Doe"))

      status(result) mustBe BAD_GATEWAY
      contentAsString(result) mustBe "System error view"
      systemErrorReference() must fullyMatch regex "[A-Z0-9]{16}"
    }

    "must fail with the check answers link without calling the backend when answers are incomplete" in new Setup {
      override protected val userAnswers: UserAnswers = emptyUserAnswers

      private val result =
        controller.onSubmit(userAnswersId)(FakeRequest().withFormUrlEncodedBody("value" -> "Jane Doe"))

      result.failed.futureValue mustBe IncompleteAnswersException(
        routes.CheckYourAnswersController.onPageLoad(userAnswersId).url,
        "Failed to build SA1 submission - Missing answer: NamePage"
      )
      verify(submissionService, never()).submit(any[SA1Submission], anyString(), any[AffinityGroup])(any[HeaderCarrier])
    }
  }

  private class Setup {
    protected val userAnswers: UserAnswers = SA1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)

    protected val sessionRepository: SessionRepository = mock(classOf[SessionRepository])
    when(sessionRepository.set(any[UserAnswers])).thenReturn(Future.successful(true))

    protected val submissionService: SA1SubmissionService = mock(classOf[SA1SubmissionService])
    when(submissionService.submit(any[SA1Submission], anyString(), any[AffinityGroup])(any[HeaderCarrier]))
      .thenReturn(
        Future.successful(Right(IFormAcknowledgement("ack-123", Instant.parse("2026-11-13T14:18:34.301Z"))))
      )

    private val view: DeclarationView = mock(classOf[DeclarationView])
    when(view.apply(any[Form[String]], any[String])(any[Request[?]], any[Messages]))
      .thenReturn(Html("Declaration view"))

    protected val systemErrorView: SystemErrorView = mock(classOf[SystemErrorView])
    when(systemErrorView.apply(any[Option[String]])(any[Request[?]], any[Messages]))
      .thenReturn(Html("System error view"))

    protected lazy val controller = new DeclarationController(
      new MockAppControllerComponents(userAnswers),
      sessionRepository,
      new DeclarationFormProvider(),
      submissionService,
      view,
      systemErrorView
    )

    protected def capturedForm(): Form[String] = {
      val captor = ArgumentCaptor.forClass(classOf[Form[String]])
      verify(view).apply(captor.capture(), any[String])(any[Request[?]], any[Messages])
      captor.getValue
    }

    protected def systemErrorReference(): String = {
      val captor = ArgumentCaptor.forClass(classOf[Option[String]])
      verify(systemErrorView).apply(captor.capture())(any[Request[?]], any[Messages])
      captor.getValue.getOrElse(fail("expected a system error reference"))
    }
  }
}
