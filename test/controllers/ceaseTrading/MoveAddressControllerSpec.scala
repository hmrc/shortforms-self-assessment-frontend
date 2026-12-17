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
import forms.ceaseTrading.MoveAddressFormProvider
import models.{Mode, NormalMode, UserAnswers}
import navigation.CeaseTradingNavigator
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import pages.ceaseTrading.MoveAddressPage
import play.api.data.Form
import play.api.i18n.Messages
import play.api.mvc.{AnyContentAsFormUrlEncoded, Request}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.ceaseTrading.MoveAddressView

import java.time.LocalDate
import scala.concurrent.Future

class MoveAddressControllerSpec extends SpecBase with MockitoSugar {

  private val validDate = LocalDate.of(1990, 5, 10)

  private val validDateData = Map(
    "moveAddressDate.day"   -> validDate.getDayOfMonth.toString,
    "moveAddressDate.month" -> validDate.getMonthValue.toString,
    "moveAddressDate.year"  -> validDate.getYear.toString
  )

  "MoveAddressController" - {

    "return OK when loading the page without a saved date" in new Setup {
      val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

      status(result) mustBe OK
      contentAsString(result) mustBe mockContent
    }

    "pre-populate the form when a date has already been saved" in
      new Setup(emptyUserAnswers.set(MoveAddressPage, validDate).success.value) {
        val result = controllerUnderTest.onPageLoad(userAnswersId, NormalMode)(FakeRequest())

        status(result) mustBe OK

        val captor: ArgumentCaptor[Form[LocalDate]] = ArgumentCaptor.forClass(classOf[Form[LocalDate]])
        verify(mockView).apply(captor.capture(), any[String], any[Mode])(any[Request[?]], any[Messages])

        val populatedForm: Form[LocalDate] = captor.getValue

        populatedForm("moveAddressDate.day").value mustBe Some("10")
        populatedForm("moveAddressDate.month").value mustBe Some("5")
        populatedForm("moveAddressDate.year").value mustBe Some("1990")
      }

    "return BAD_REQUEST when the submitted date is invalid" in new Setup {
      val request: FakeRequest[AnyContentAsFormUrlEncoded] =
        FakeRequest(POST, "/").withFormUrlEncodedBody(
          "moveAddressDate.day"   -> "31",
          "moveAddressDate.month" -> "2",
          "moveAddressDate.year"  -> "2000"
        )

      val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustBe BAD_REQUEST
      contentAsString(result) mustBe mockContent
    }

    "save the date and redirect after a valid submission" in new Setup {
      when(sessionRepository.set(any[UserAnswers])).thenReturn(Future.successful(true))
      when(navigator.nextPage(eqTo(MoveAddressPage), eqTo(NormalMode), any[UserAnswers]))
        .thenReturn(controllers.routes.IndexController.onPageLoad())

      val request: FakeRequest[AnyContentAsFormUrlEncoded] =
        FakeRequest(POST, "/").withFormUrlEncodedBody(validDateData.toSeq*)

      private val result = controllerUnderTest.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(controllers.routes.IndexController.onPageLoad().url)

      val captor: ArgumentCaptor[UserAnswers] = ArgumentCaptor.forClass(classOf[UserAnswers])
      verify(sessionRepository).set(captor.capture())
      captor.getValue.get(MoveAddressPage) mustBe Some(validDate)

      val navigatorAnswersCaptor: ArgumentCaptor[UserAnswers] = ArgumentCaptor.forClass(classOf[UserAnswers])
      verify(navigator).nextPage(eqTo(MoveAddressPage), eqTo(NormalMode), navigatorAnswersCaptor.capture())
      navigatorAnswersCaptor.getValue.get(MoveAddressPage) mustBe Some(validDate)
    }
  }

  private class Setup(
    userAnswers: UserAnswers = emptyUserAnswers
  ) {
    protected val mockView: MoveAddressView            = mock
    protected val mockContent                          = "MoveAddressView"
    protected val sessionRepository: SessionRepository = mock
    private val formProvider                           = new MoveAddressFormProvider()
    protected val navigator: CeaseTradingNavigator     = mock

    when(mockView.apply(any[Form[LocalDate]], any[String], any[Mode])(any[Request[?]], any[Messages]))
      .thenReturn(Html(mockContent))

    protected lazy val controllerUnderTest = new MoveAddressController(
      new MockAppControllerComponents(userAnswers),
      formProvider,
      sessionRepository,
      navigator,
      mockView
    )
  }
}
