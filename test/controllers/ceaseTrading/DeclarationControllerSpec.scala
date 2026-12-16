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
import forms.ceaseTrading.DeclarationFormProvider
import models.UserAnswers
import models.ceaseTrading.Declaration
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import play.api.data.{Form, FormError}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.ceaseTrading.DeclarationView

import scala.concurrent.Future

class DeclarationControllerSpec extends SpecBase with MockitoSugar {

  "Declaration Controller" - {

    "must return OK and the correct view for a GET" in new Setup {
      private val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent
    }
  }

  "must redirect to the next page when valid data is submitted" in new Setup {
    when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

    val request =
      FakeRequest()
        .withFormUrlEncodedBody(("fullName", "Arman"), ("capacity", "MMA Fighter"))

    private val result = controllerUnderTest.onSubmit(userAnswersId)(request)

    status(result) mustEqual SEE_OTHER
    redirectLocation(
      result
    ).value mustEqual controllers.ceaseTrading.routes.DeclarationController // TODO: Change to Confirmation Controller
      .onPageLoad(userAnswersId)
      .url
  }

  "must return a Bad Request and errors when invalid data is submitted" in new Setup {
    val request =
      FakeRequest()
        .withFormUrlEncodedBody(("fullName", ""), ("capacity", "Director"))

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
        "ceaseTrading.declaration.error.fullName.required"
      )
    )
  }

  private class Setup(
    userAnswers: UserAnswers = emptyUserAnswers
  ) {
    protected val mockView: DeclarationView = mock[DeclarationView]
    protected val mockContent               = "DeclarationView"

    when(mockView(any(), any())(any(), any()))
      .thenReturn(Html(mockContent))

    protected val mockSessionRepository: SessionRepository = mock[SessionRepository]

    private val formProvider = new DeclarationFormProvider()
    protected val form       = formProvider()

    protected lazy val controllerUnderTest = new DeclarationController(
      new MockAppControllerComponents(userAnswers),
      mockSessionRepository,
      formProvider,
      mockView
    )
  }
}
