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

package navigation

import base.SpecBase
import models.*
import pages.*
import pages.ceaseTrading.*

class CeaseTradingNavigatorSpec extends SpecBase {

  val navigator = new CeaseTradingNavigator

  "CeaseTradingNavigator" - {

    "in Normal mode" - {

      "must go to Start page when page doesn't exist in route map" in {
        case object UnknownPage extends Page

        navigator.nextPage(
          UnknownPage,
          NormalMode,
          emptyUserAnswers
        ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
      }

      "when AreYouAnAgent page" - {

        "must go to AreYouAnAgent page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to WhyStopSelfEmployment page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, false).success.value

          navigator.nextPage(AreYouAnAgentPage, NormalMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
              .onPageLoad(userAnswersId, NormalMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            AreYouAnAgentPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when WhyStopSelfEmployment page" - {

        "must go to stop being self employed date page" in {
          navigator.nextPage(
            WhyStopSelfEmploymentPage,
            NormalMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
              .onPageLoad(
                userAnswersId,
                NormalMode
              ) // TODO: Change this to stop being self employed date page once its built
        }
      }
    }

    "in Check mode" - {

      "must go to AreYouAnAgent page when page doesn't exist in check route map" in {
        case object UnknownPage extends Page

        navigator.nextPage(
          UnknownPage,
          CheckMode,
          emptyUserAnswers
        ) mustBe
          controllers.ceaseTrading.routes.AreYouAnAgentController
            .onPageLoad(userAnswersId, CheckMode)
      }

      "when AreYouAnAgent page" - {

        "must go to AreYouAnAgent page when answer is yes" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to AreYouAnAgent page when answer is no" in {
          val userAnswers =
            emptyUserAnswers.set(AreYouAnAgentPage, false).success.value

          navigator.nextPage(AreYouAnAgentPage, CheckMode, userAnswers) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode)
        }

        "must go to Start page when answer is missing" in {
          navigator.nextPage(
            AreYouAnAgentPage,
            CheckMode,
            emptyUserAnswers
          ) mustBe controllers.ceaseTrading.routes.StartController.onPageLoad()
        }
      }

      "when WhyStopSelfEmployment page" - {

        "must go to AreYouAnAgent page in CheckMode" in {
          navigator.nextPage(
            WhyStopSelfEmploymentPage,
            CheckMode,
            emptyUserAnswers
          ) mustBe
            controllers.ceaseTrading.routes.AreYouAnAgentController
              .onPageLoad(userAnswersId, CheckMode)
        }
      }
    }
  }
}
