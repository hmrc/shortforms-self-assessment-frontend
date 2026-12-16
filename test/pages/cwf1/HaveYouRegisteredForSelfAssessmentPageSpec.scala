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

package pages.cwf1

import base.SpecBase
import pages.EnterUTRPage

class HaveYouRegisteredForSelfAssessmentPageSpec extends SpecBase {

  "HaveYouRegisteredForSelfAssessmentPage" - {

    "cleanup" - {

      "must remove EnterUTRPage when false is selected" in {

        val userAnswers = emptyUserAnswers
          .set(EnterUTRPage, "12345678900")
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(HaveYouRegisteredForSelfAssessmentPage, false)
          .success
          .value

        updatedUserAnswers.get(EnterUTRPage) mustBe None
      }

      "must not remove EnterUTRPage when true is selected" in {

        val userAnswers = emptyUserAnswers
          .set(EnterUTRPage, "12345678900")
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(HaveYouRegisteredForSelfAssessmentPage, true)
          .success
          .value

        updatedUserAnswers.get(EnterUTRPage) mustBe Some("12345678900")
      }

      "must not remove EnterUTRPage when no value is provided" in {

        val userAnswers = emptyUserAnswers
          .set(EnterUTRPage, "12345678900")
          .success
          .value

        val updatedUserAnswers = HaveYouRegisteredForSelfAssessmentPage
          .cleanup(None, userAnswers)
          .success
          .value

        updatedUserAnswers.get(EnterUTRPage) mustBe Some("12345678900")
      }
    }
  }
}
