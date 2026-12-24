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
import forms.ceaseTrading.AgentDetailsFormProvider
import models.ceaseTrading.AgentDetails
import models.{NormalMode, UserAnswers}
import navigation.{CeaseTradingNavigator, FakeNavigator}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import pages.ceaseTrading.{AgentDetailsPage, AreYouAnAgentPage}
import play.api.data.{Form, FormError}
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.ceaseTrading.AgentDetailsView

import scala.concurrent.Future

class AgentDetailsControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  "AgentDetails Controller" - {

    "must return OK and the correct view for a GET" in new Setup(
      emptyUserAnswers.set(AreYouAnAgentPage, true).success.value
    ) {

      private val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent
    }

    "must populate the view correctly on a GET when the question has previously been answered" in new Setup(
      userAnswers = emptyUserAnswers
        .set(AreYouAnAgentPage, true)
        .success
        .value
        .set(AgentDetailsPage, AgentDetails("value 1", Some("value 2")))
        .success
        .value
    ) {
      private val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent

      val formCaptor = ArgumentCaptor.forClass(classOf[Form[AgentDetails]])

      verify(mockView).apply(
        formCaptor.capture(),
        eqTo(userAnswersId),
        eqTo(NormalMode)
      )(any(), any())

      formCaptor.getValue.value mustBe Some(
        AgentDetails("value 1", Some("value 2"))
      )
    }

    "must redirect to the next page when valid data is submitted" in new Setup(
      emptyUserAnswers.set(AreYouAnAgentPage, true).success.value
    ) {

      when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

      val request =
        FakeRequest()
          .withFormUrlEncodedBody(("fullName", "value 1"), ("clientReference", "value 2"))

      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual onwardRoute.url

      verify(mockSessionRepository).set(any())
    }

    "must return a Bad Request and errors when invalid data is submitted" in new Setup(
      emptyUserAnswers.set(AreYouAnAgentPage, true).success.value
    ) {
      val request =
        FakeRequest()
          .withFormUrlEncodedBody(
            ("fullName", "")
          )

      val boundForm =
        form.bind(
          Map(
            "fullName" -> ""
          )
        )

      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual BAD_REQUEST
      contentAsString(result) mustEqual mockContent

      val formCaptor = ArgumentCaptor.forClass(classOf[Form[AgentDetails]])

      verify(mockView).apply(
        formCaptor.capture(),
        eqTo(userAnswersId),
        eqTo(NormalMode)
      )(any(), any())

      formCaptor.getValue.errors must contain(
        FormError(
          "fullName",
          "ceaseTrading.agentDetails.error.fullName.required"
        )
      )
    }

    "must redirect to Are you an agent when that asnwer hasn't been provided" in new Setup {
      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual SEE_OTHER

      redirectLocation(result) mustBe Some(routes.AreYouAnAgentController.onPageLoad(userAnswersId, NormalMode).url)
    }

    "must redirect to Are you an agent when that answer is no" in new Setup(
      emptyUserAnswers.set(AreYouAnAgentPage, false).success.value
    ) {
      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustEqual SEE_OTHER

      redirectLocation(result) mustBe Some(routes.AreYouAnAgentController.onPageLoad(userAnswersId, NormalMode).url)
    }
  }

  private class Setup(
    userAnswers: UserAnswers = emptyUserAnswers
  ) {
    protected val mockView: AgentDetailsView = mock[AgentDetailsView]
    protected val mockContent                = "AgentDetailsView"

    when(mockView(any(), any(), any())(any(), any()))
      .thenReturn(Html(mockContent))

    private val formProvider = new AgentDetailsFormProvider()
    protected val form       = formProvider()

    protected val mockSessionRepository: SessionRepository = mock[SessionRepository]

    protected lazy val controllerUnderTest = new AgentDetailsController(
      new MockAppControllerComponents(userAnswers),
      mockSessionRepository,
      new CeaseTradingNavigator with FakeNavigator(onwardRoute),
      formProvider,
      mockView
    )
  }
}
