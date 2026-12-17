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

package viewmodels.checkAnswers.sa1

import base.{SA1UserAnswersFixtures, SpecBase}
import models.UserAnswers
import pages.sa1.*
import play.api.i18n.Messages
import play.api.test.Helpers.stubMessages

class CheckYourAnswersSummarySpec extends SpecBase {

  private given Messages = stubMessages()

  private val complete: UserAnswers = SA1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)

  "completeness" - {

    "must be true when all mandatory and conditional answers are present" in {
      CheckYourAnswersSummary.isComplete(complete) mustBe true
    }

    "must be false when a mandatory answer is missing" in {
      CheckYourAnswersSummary.isComplete(complete.delete(NamePage)) mustBe false
    }

    "must be false when a conditional previous-name answer is missing" in {
      CheckYourAnswersSummary.isComplete(complete.update(AddPreviousLastNamePage, true)) mustBe false
    }

    "must be false when the selected no-NINO reason is missing" in {
      val missingReason = complete.update(DoYouHaveANinoPage, false).delete(NoNinoReasonPage)

      CheckYourAnswersSummary.isComplete(missingReason) mustBe false
    }

    "must be false when a selected reason date is missing" in {
      CheckYourAnswersSummary.isComplete(complete.delete(DateUntaxedIncomeDirectorPage)) mustBe false
    }
  }
}
