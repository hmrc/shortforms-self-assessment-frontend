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
import models.UserAnswers
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import pages.cwf1.AreYouAnAgentPage
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import views.html.cwf1.MissingInformationView

class MissingInformationControllerSpec extends SpecBase with MockitoSugar {

  private val completeAnswers = Cwf1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)

  "MissingInformation Controller" - {

    "must return OK and the correct view for a GET when information is missing" in new Setup(
      completeAnswers.update(AreYouAnAgentPage, true)
    ) {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual "Missing information view"
    }

    "must redirect to Check your answers for a GET when nothing is missing" in new Setup(completeAnswers) {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual routes.CheckYourAnswersController.onPageLoad(userAnswersId).url
    }
  }

  private class Setup(userAnswers: UserAnswers) {
    private val stubView: MissingInformationView = mock

    when(stubView.apply(eqTo(userAnswersId))(any(), any())).thenReturn(Html("Missing information view"))

    val controllerUnderTest = new MissingInformationController(
      new MockAppControllerComponents(userAnswers),
      stubView
    )
  }
}
