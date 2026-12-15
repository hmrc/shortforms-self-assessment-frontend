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
import controllers.MockAppControllerComponents
import forms.cwf1.DeclarationFormProvider
import models.cwf1.Declaration
import models.UserAnswers
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import play.api.data.{Form, FormError}
import pages.cwf1.AreYouAnAgentPage
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import views.html.SystemErrorView
import views.html.cwf1.DeclarationView

class DeclarationControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  "Declaration Controller" - {

    "must return OK and the correct view for a GET" in new Setup {
      private val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent
    }

    "must redirect to the missing information page for a GET when information is missing" in new Setup(
      incompleteAnswers
    ) {
      private val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual routes.MissingInformationController.onPageLoad(userAnswersId).url
    }

    "must show the system error page for a POST when the answers are no longer complete" in new Setup(
      incompleteAnswers
    ) {
      val request =
        FakeRequest()
          .withFormUrlEncodedBody(("fullName", "scott"), ("capacity", "agent"))

      private val result = controllerUnderTest.onSubmit(userAnswersId)(request)

      status(result) mustEqual INTERNAL_SERVER_ERROR
      contentAsString(result) mustEqual "SystemErrorView"

      val referenceCaptor = ArgumentCaptor.forClass(classOf[Option[String]])
      verify(mockSystemErrorView).apply(referenceCaptor.capture())(any(), any())
      referenceCaptor.getValue.value must fullyMatch regex "[A-Z0-9]{16}"
    }

    "must redirect to the next page when valid data is submitted" in new Setup {
      val request =
        FakeRequest()
          .withFormUrlEncodedBody(("fullName", "scott"), ("capacity", "agent"))

      private val result = controllerUnderTest.onSubmit(userAnswersId)(request)

      status(result) mustEqual SEE_OTHER // TODO: this redirected to correct link as part of DTR-9725
      redirectLocation(result).value mustEqual controllers.cwf1.routes.DeclarationController
        .onPageLoad(userAnswersId)
        .url

    }

    "must return a Bad Request and errors when invalid data is submitted" in new Setup {
      val request =
        FakeRequest()
          .withFormUrlEncodedBody(("value", "invalid value"))

      val boundForm = form.bind(Map("value" -> "invalid value"))

      private val result = controllerUnderTest.onSubmit(userAnswersId)(request)

      status(result) mustEqual BAD_REQUEST

      contentAsString(result) mustEqual "DeclarationView"

      val formCaptor = ArgumentCaptor.forClass(classOf[Form[Declaration]])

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
  }

  private def completeAnswers: UserAnswers   = Cwf1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)
  private def incompleteAnswers: UserAnswers = completeAnswers.update(AreYouAnAgentPage, true)

  private class Setup(
    userAnswers: UserAnswers = completeAnswers
  ) {
    protected val mockView: DeclarationView = mock[DeclarationView]
    protected val mockContent               = "DeclarationView"

    when(mockView(any(), any())(any(), any()))
      .thenReturn(Html(mockContent))

    protected val mockSystemErrorView: SystemErrorView = mock[SystemErrorView]
    when(mockSystemErrorView(any())(any(), any()))
      .thenReturn(Html("SystemErrorView"))

    private val formProvider = new DeclarationFormProvider()
    protected val form       = formProvider()

    protected lazy val controllerUnderTest = new DeclarationController(
      new MockAppControllerComponents(userAnswers),
      formProvider,
      mockView,
      mockSystemErrorView
    )
  }
}
