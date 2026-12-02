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

class DoYouHaveAPreviousLastNamePageSpec extends SpecBase {

  "DoYouHaveAPreviousLastNamePage" - {

    "cleanup" - {

      "must remove EnterPreviousLastNamePage when false is selected" in {

        val userAnswers      = emptyUserAnswers
          .set(EnterPreviousLastNamePage, "John")
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(DoYouHaveAPreviousLastNamePage, false)
          .success
          .value

        updatedUserAnswers.get(EnterPreviousLastNamePage) mustBe None
      }

      "must not remove EnterPreviousLastNamePage when true is selected" in {

        val userAnswers      = emptyUserAnswers
          .set(EnterPreviousLastNamePage, "John")
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(DoYouHaveAPreviousLastNamePage, true)
          .success
          .value

        updatedUserAnswers.get(EnterPreviousLastNamePage) mustBe Some("John")
      }

      "must not remove EnterPreviousLastNamePage when no value is provided" in {

        val userAnswers      = emptyUserAnswers
          .set(EnterPreviousLastNamePage, "John")
          .success
          .value

        val updatedUserAnswers = DoYouHaveAPreviousLastNamePage
          .cleanup(None, userAnswers)
          .success
          .value

        updatedUserAnswers.get(EnterPreviousLastNamePage) mustBe Some("John")
      }
    }
  }
}
