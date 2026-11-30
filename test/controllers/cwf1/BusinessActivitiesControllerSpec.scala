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
import forms.cwf1.BusinessActivitiesFormProvider
import models.cwf1.BusinessActivities
import models.{NormalMode, UserAnswers}
import navigation.Cwf1Navigator
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import pages.cwf1.BusinessActivitiesPage
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import repositories.SessionRepository
import views.html.cwf1.BusinessActivitiesView

import scala.concurrent.Future

class BusinessActivitiesControllerSpec extends SpecBase with MockitoSugar {

  private val onwardRoute = Call("GET", "/foo")

  private lazy val businessActivitiesRoute =
    controllers.cwf1.routes.BusinessActivitiesController.onPageLoad(userAnswersId, NormalMode).url

  "BusinessActivities Controller" - {

    "must populate the view correctly onPageLoad when the question has previously been answered" in new Setup {
      override protected val userAnswers: UserAnswers =
        emptyUserAnswers.set(BusinessActivitiesPage, answer).success.value

      private val result = controller.onPageLoad(userAnswersId, NormalMode)(FakeRequest(GET, businessActivitiesRoute))

      status(result) mustEqual OK
      contentAsString(result) mustEqual mockContent

      verify(mockView).apply(eqTo(form.fill(answer)), eqTo(userAnswersId), eqTo(NormalMode))(any(), any())
    }

    "must redirect to the next page when valid data is submitted" in new Setup {
      when(mockSessionRepository.set(any[UserAnswers])) thenReturn Future.successful(true)
      when(mockNavigator.nextPage(any(), any(), any())) thenReturn onwardRoute

      private val request = FakeRequest(POST, businessActivitiesRoute)
        .withFormUrlEncodedBody(
          "value[0]" -> BusinessActivities.Director.toString,
          "value[1]" -> BusinessActivities.Examiner.toString
        )

      private val result = controller.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual onwardRoute.url
    }

    "must return a Bad Request and errors when select multi values along with other" in new Setup {
      private val request = FakeRequest(POST, businessActivitiesRoute)
        .withFormUrlEncodedBody(
          "value[0]" -> BusinessActivities.Director.toString,
          "value[1]" -> BusinessActivities.Other.toString
        )
      private val result  = controller.onSubmit(userAnswersId, NormalMode)(request)

      status(result) mustEqual BAD_REQUEST
      contentAsString(result) mustEqual mockContent

    }

    "must return a Bad Request and errors when an invalid business activities data is submitted" in new Setup {
      private val request = FakeRequest(POST, businessActivitiesRoute)
        .withFormUrlEncodedBody("value[0]" -> "invalid value")

      private val result    = controller.onSubmit(userAnswersId, NormalMode)(request)
      private val boundForm = form.bind(Map("value[0]" -> "invalid value"))

      status(result) mustEqual BAD_REQUEST
      contentAsString(result) mustEqual mockContent

      verify(mockView).apply(eqTo(boundForm), eqTo(userAnswersId), eqTo(NormalMode))(any(), any())
    }

  }

  private class Setup {
    protected val userAnswers: UserAnswers        = emptyUserAnswers
    protected val answer: Set[BusinessActivities] = Set(BusinessActivities.Director, BusinessActivities.Director)

    protected val mockSessionRepository: SessionRepository = mock
    protected val mockNavigator: Cwf1Navigator             = mock
    protected val mockView: BusinessActivitiesView         = mock
    protected val mockContent                              = "BusinessActivitiesView"

    private val formProvider = new BusinessActivitiesFormProvider()
    protected val form       = formProvider()

    when(mockView(any(), any(), any())(any(), any())) thenReturn Html(mockContent)

    protected lazy val controller = new BusinessActivitiesController(
      new MockAppControllerComponents(userAnswers),
      mockSessionRepository,
      mockNavigator,
      formProvider,
      mockView
    )
  }
}
