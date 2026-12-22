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
import models.UserAnswers
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import play.api.i18n.Messages
import play.api.mvc.Request
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import views.html.ceaseTrading.CheckYourAnswersView

class CheckYourAnswersControllerSpec extends SpecBase with MockitoSugar {

  "CheckYourAnswers Controller" - {

    "must return OK and the correct view for a GET" in new Setup {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual stubContent
    }

    "must redirect to the declaration for a POST" in new Setup {
      val result = controllerUnderTest.onSubmit(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual
        routes.DeclarationController.onPageLoad(userAnswersId).url
    }
  }

  private class Setup {
    protected val stubContent: String          = "Check your answers view"
    private val stubView: CheckYourAnswersView = mock
    protected val userAnswers: UserAnswers     = emptyUserAnswers

    when(
      stubView.apply(
        any[String]
      )(any[Request[_]], any[Messages])
    ).thenReturn(Html(stubContent))

    val controllerUnderTest = new CheckYourAnswersController(
      new MockAppControllerComponents(userAnswers),
      stubView
    )
  }
}
