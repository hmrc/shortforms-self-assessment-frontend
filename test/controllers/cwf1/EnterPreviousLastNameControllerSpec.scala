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

import base.SpecBase
import controllers.MockAppControllerComponents
import forms.cwf1.EnterPreviousLastNameFormProvider
import models.{CheckMode, NormalMode, UserAnswers}
import navigation.{Cwf1Navigator, FakeNavigator}
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, verifyNoInteractions, when}
import org.scalatestplus.mockito.MockitoSugar
import pages.cwf1.{DoYouHaveAPreviousLastNamePage, EnterPreviousLastNamePage}
import play.api.data.Form
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.cwf1.EnterPreviousLastNameView

import scala.concurrent.Future

class EnterPreviousLastNameControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")


  private val previousLastNameAnswers: UserAnswers = emptyUserAnswers.update(DoYouHaveAPreviousLastNamePage, true)

  "EnterPreviousLastName Controller" - {

    "must return OK and the correct view for a GET" in new Setup {
      val userAnswers: UserAnswers = previousLastNameAnswers

      private val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent

      verify(mockView).apply(
        eqTo(form),
        eqTo(userAnswersId),
        eqTo(NormalMode)
      )(any(), any())
    }

    "must populate the view correctly on a GET when the question has previously been answered" in new Setup {
      val userAnswers: UserAnswers =
        previousLastNameAnswers.update(EnterPreviousLastNamePage, "Scott")

      private val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent

      verify(mockView).apply(
        eqTo(form.fill("Scott")),
        eqTo(userAnswersId),
        eqTo(NormalMode)
      )(any(), any())
    }

    "must redirect to the next page when valid data is submitted" in new Setup {
      val userAnswers: UserAnswers = previousLastNameAnswers
      private val request          = FakeRequest().withFormUrlEncodedBody(("value", "Scott"))

      when(mockSessionRepository.set(any[UserAnswers]))
        .thenReturn(Future.successful(true))

      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual onwardRoute.url

      verify(mockSessionRepository).set(any())
    }

    "must return a Bad Request and errors when invalid data is submitted" in new Setup {
      val userAnswers: UserAnswers = previousLastNameAnswers
      private val request          = FakeRequest().withFormUrlEncodedBody(("value", "!¬urer+++"))
      private val boundForm        = form.bind(Map("value" -> "!¬urer+++"))

      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual BAD_REQUEST
      contentAsString(result) mustEqual mockContent

      verify(mockView).apply(
        eqTo(boundForm),
        eqTo(userAnswersId),
        eqTo(NormalMode)
      )(any(), any())
    }

    "must redirect to the do you have a previous last name question WHEN" - {
      "it was answered no on a GET" in new Setup {
        val userAnswers: UserAnswers = emptyUserAnswers.update(DoYouHaveAPreviousLastNamePage, false)
        private val result           = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouHaveAPreviousLastNameController
          .onPageLoad(userAnswersId, NormalMode)
          .url
        verifyNoInteractions(mockView)
      }

      "it was answered no on a POST" in new Setup {
        val userAnswers: UserAnswers = emptyUserAnswers.update(DoYouHaveAPreviousLastNamePage, false)
        private val request          = FakeRequest().withFormUrlEncodedBody(("value", "Scott"))
        private val result           = controllerUnderTest.onSubmit(userAnswersId, CheckMode)(request)

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouHaveAPreviousLastNameController
          .onPageLoad(userAnswersId, CheckMode)
          .url
        verifyNoInteractions(mockSessionRepository)
      }

      "it was NOT answered at all on a GET" in new Setup {
        val userAnswers: UserAnswers = emptyUserAnswers
        private val result           = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouHaveAPreviousLastNameController
          .onPageLoad(userAnswersId, NormalMode)
          .url
        verifyNoInteractions(mockView)
      }

      "it was NOT answered at all on a POST" in new Setup {
        val userAnswers: UserAnswers = emptyUserAnswers
        private val request          = FakeRequest().withFormUrlEncodedBody(("value", "Scott"))
        private val result           = controllerUnderTest.onSubmit(userAnswersId, CheckMode)(request)

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouHaveAPreviousLastNameController
          .onPageLoad(userAnswersId, CheckMode)
          .url
        verifyNoInteractions(mockSessionRepository)
      }
    }
  }

  abstract private class Setup {
    protected val userAnswers: UserAnswers

    protected val mockSessionRepository: SessionRepository = mock
    protected val mockView: EnterPreviousLastNameView      = mock
    protected val mockContent                              = "EnterPreviousLastName"
    private val enterPreviousLastNameFormProvider          = new EnterPreviousLastNameFormProvider()
    protected val form: Form[String]                       = enterPreviousLastNameFormProvider()

    when(mockView(any(), any(), any())(any(), any())) thenReturn Html(mockContent)

    protected lazy val controllerUnderTest = new EnterPreviousLastNameController(
      mockSessionRepository,
      new Cwf1Navigator with FakeNavigator(onwardRoute),
      enterPreviousLastNameFormProvider,
      new MockAppControllerComponents(userAnswers),
      mockView
    )
  }
}
