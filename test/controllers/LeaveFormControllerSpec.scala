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

package controllers

import base.SpecBase
import models.ServiceProps
import org.mockito.ArgumentMatchers.{any, eq => eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import views.html.LeaveFormView

class LeaveFormControllerSpec extends SpecBase with MockitoSugar {

  "LeaveFormController" - {

    "must return OK and display the interruption page for a valid SA1 journey" in new Setup {
      private val request =
        FakeRequest(GET, "/self-assessment-forms/sa1/leave-form")

      private val result =
        controllerUnderTest.onPageLoad("sa1")(request)

      status(result) mustBe OK
      contentAsString(result) mustBe mockContent

      verify(mockView).apply(
        eqTo(
          ServiceProps(
            "service.sa1.name",
            "/self-assessment-forms/sa1/start",
            "/self-assessment-forms/sa1/leave-form"
          )
        )
      )(any(), any())
    }

    "must return OK for a valid CWF1 journey" in new Setup {
      private val request =
        FakeRequest(GET, "/self-assessment-forms/cwf1/leave-form")

      private val result =
        controllerUnderTest.onPageLoad("cwf1")(request)

      status(result) mustBe OK

      verify(mockView).apply(
        eqTo(
          ServiceProps(
            "service.cwf1.name",
            "/self-assessment-forms/cwf1/start",
            "/self-assessment-forms/cwf1/leave-form"
          )
        )
      )(any(), any())
    }

    "must return OK for a valid Cease Trading journey" in new Setup {
      private val request =
        FakeRequest(GET, "/self-assessment-forms/ceasetrading/leave-form")

      private val result =
        controllerUnderTest.onPageLoad("ceasetrading")(request)

      status(result) mustBe OK

      verify(mockView).apply(
        eqTo(
          ServiceProps(
            "service.ceasetrading.name",
            "/self-assessment-forms/ceasetrading/start",
            "/self-assessment-forms/ceasetrading/leave-form"
          )
        )
      )(any(), any())
    }
  }

  private class Setup {
    protected val mockView: LeaveFormView = mock[LeaveFormView]
    protected val mockContent             = "LeaveFormView"

    when(mockView(any())(any(), any()))
      .thenReturn(Html(mockContent))

    protected lazy val controllerUnderTest =
      new LeaveFormController(
        new MockAppControllerComponents(emptyUserAnswers),
        mockView
      )
  }
}
