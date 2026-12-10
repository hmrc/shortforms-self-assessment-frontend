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

package controllers.ceaseTrading

import base.SpecBase
import controllers.MockAppControllerComponents
import forms.ceaseTrading.DoYouHaveUtrFormProvider
import models.{NormalMode, UserAnswers}
import navigation.{CeaseTradingNavigator, FakeNavigator}
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalactic.Prettifier.default
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.mockito.MockitoSugar.mock
import pages.ceaseTrading.DoYouHaveUtrPage
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.ceaseTrading.DoYouHaveUtrView

import scala.concurrent.Future

class DoYouHaveUtrControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  "DoYouHaveUtr Controller" - {

    "must return OK and the correct view for a GET" in new Setup(
      emptyUserAnswers
    ) {

      val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent
    }
  }

  "must populate the view correctly on a GET when the question has previously been answered" in new Setup(
    emptyUserAnswers.set(DoYouHaveUtrPage, true).success.value
  ) {

    val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

    status(result) mustEqual OK
    contentAsString(result) mustEqual mockContent

    verify(mockView).apply(
      eqTo(form.fill(true)),
      eqTo(userAnswersId),
      eqTo(NormalMode)
    )(any(), any())
  }

  "must redirect to the next page when valid data is submitted" in new Setup(
    emptyUserAnswers
  ) {
    when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

    val request =
      FakeRequest()
        .withFormUrlEncodedBody(("value", "true"))

    val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

    status(result) mustEqual SEE_OTHER
    redirectLocation(result).value mustEqual onwardRoute.url

    verify(mockSessionRepository).set(any())
  }

  "must return a Bad Request and errors when invalid data is submitted" in new Setup(
    emptyUserAnswers
  ) {
    val request =
      FakeRequest()
        .withFormUrlEncodedBody(("value", ""))

    val boundForm = form.bind(Map("value" -> ""))

    val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

    status(result) mustEqual BAD_REQUEST
    contentAsString(result) mustEqual mockContent

    verify(mockView).apply(
      eqTo(boundForm),
      eqTo(userAnswersId),
      eqTo(NormalMode)
    )(any(), any())
  }

  private class Setup(userAnswers: UserAnswers) {

    protected val mockSessionRepository: SessionRepository = mock[SessionRepository]
    protected val mockView: DoYouHaveUtrView               = mock
    protected val mockContent                              = "DoYouHaveUtr"
    private val formProvider                               = new DoYouHaveUtrFormProvider()
    protected val form                                     = formProvider()

    when(mockView(any(), any(), any())(any(), any()))
      .thenReturn(Html(mockContent))

    protected lazy val controllerUnderTest = new DoYouHaveUtrController(
      new MockAppControllerComponents(userAnswers),
      mockSessionRepository,
      new CeaseTradingNavigator with FakeNavigator(onwardRoute),
      formProvider,
      mockView
    )
  }
}
