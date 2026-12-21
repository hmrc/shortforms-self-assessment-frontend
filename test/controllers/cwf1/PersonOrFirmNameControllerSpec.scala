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
import forms.cwf1.PersonOrFirmNameFormProvider
import models.{CheckMode, NormalMode, UserAnswers}
import navigation.{Cwf1Navigator, FakeNavigator}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, verifyNoInteractions, when}
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.mockito.MockitoSugar.mock
import pages.cwf1.{DoYouWorkForAnotherPersonOrFirmPage, PersonOrFirmNamePage}
import play.api.data.Form
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.cwf1.PersonOrFirmNameView

import scala.concurrent.Future
import scala.language.postfixOps

class PersonOrFirmNameControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  private val worksForAnotherAnswers: UserAnswers =
    emptyUserAnswers.update(DoYouWorkForAnotherPersonOrFirmPage, true)

  "PersonOrFirmName Controller" - {
    "must populate the view correctly on a GET when the question has previously been answered" in new Setup(
      worksForAnotherAnswers.update(PersonOrFirmNamePage, "answer")
    ) {

      val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent

      val formCaptor = ArgumentCaptor.forClass(classOf[Form[String]])

      verify(mockView).apply(
        formCaptor.capture(),
        eqTo(userAnswersId),
        eqTo(NormalMode)
      )(any(), any())

      formCaptor.getValue.value mustBe Some("answer")
    }

    "must redirect to the next page when valid data is submitted" in new Setup {
      when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

      val request =
        FakeRequest()
          .withFormUrlEncodedBody(("value", "answer"))

      val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual onwardRoute.url

      private val captor = ArgumentCaptor forClass classOf[UserAnswers]
      verify(mockSessionRepository).set(captor.capture())
      captor.getValue.get(PersonOrFirmNamePage) mustBe Some("answer")
    }

    "must return a Bad Request and errors when invalid data is submitted" in new Setup {
      val request   = FakeRequest().withFormUrlEncodedBody(("value", ""))
      val boundForm = form.bind(Map("value" -> ""))

      val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual BAD_REQUEST
      contentAsString(result) mustEqual mockContent
    }

    "must redirect to the do you work for another person or firm question WHEN" - {
      "it was answered no on a GET" in new Setup(emptyUserAnswers.update(DoYouWorkForAnotherPersonOrFirmPage, false)) {
        private val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouWorkForAnotherPersonOrFirmController
          .onPageLoad(userAnswersId, NormalMode)
          .url
        verifyNoInteractions(mockView)
      }

      "it was answered no on a POST" in new Setup(emptyUserAnswers.update(DoYouWorkForAnotherPersonOrFirmPage, false)) {
        private val request = FakeRequest().withFormUrlEncodedBody(("value", "answer"))
        private val result  = controllerUnderTest.onSubmit(userAnswersId, CheckMode)(request)

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouWorkForAnotherPersonOrFirmController
          .onPageLoad(userAnswersId, CheckMode)
          .url
        verifyNoInteractions(mockSessionRepository)
      }

      "it was NOT answered at all on a GET" in new Setup(emptyUserAnswers) {
        private val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouWorkForAnotherPersonOrFirmController
          .onPageLoad(userAnswersId, NormalMode)
          .url
        verifyNoInteractions(mockView)
      }

      "it was NOT answered at all on a POST" in new Setup(emptyUserAnswers) {
        private val request = FakeRequest().withFormUrlEncodedBody(("value", "answer"))
        private val result  = controllerUnderTest.onSubmit(userAnswersId, CheckMode)(request)

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.DoYouWorkForAnotherPersonOrFirmController
          .onPageLoad(userAnswersId, CheckMode)
          .url
        verifyNoInteractions(mockSessionRepository)
      }
    }
  }

  private class Setup(
    userAnswers: UserAnswers = worksForAnotherAnswers
  ) {

    protected val mockView: PersonOrFirmNameView = mock
    protected val mockContent                    = "PersonOrFirmNameView"

    when(mockView(any(), any(), any())(any(), any()))
      .thenReturn(Html(mockContent))

    private val formProvider = new PersonOrFirmNameFormProvider()
    protected val form       = formProvider()

    protected val mockSessionRepository: SessionRepository = mock

    protected lazy val controllerUnderTest = new PersonOrFirmNameController(
      new MockAppControllerComponents(userAnswers),
      mockSessionRepository,
      new Cwf1Navigator with FakeNavigator(onwardRoute),
      formProvider,
      mockView
    )
  }
}
