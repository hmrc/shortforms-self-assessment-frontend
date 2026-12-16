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

package viewmodels.checkAnswers.cwf1

import base.{Cwf1UserAnswersFixtures, SpecBase}
import models.{CheckMode, UserAnswers}
import models.address.{AddressDetails, ConfirmedAddress}
import models.cwf1.AgentDetails
import org.scalatest.EitherValues
import org.scalatest.prop.TableDrivenPropertyChecks
import pages.cwf1.*
import pages.{EnterNiNumberPage, EnterUTRPage, Page}
import play.api.i18n.Messages
import play.api.test.Helpers.stubMessages

import java.time.LocalDate

class CheckYourAnswersSummarySpec extends SpecBase with TableDrivenPropertyChecks with EitherValues {

  private given Messages = stubMessages()

  private val complete: UserAnswers = Cwf1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)

  "a section's rows" - {

    val outstanding = complete.update(HaveYouRegisteredForSelfAssessmentPage, true)
    val utrPage     = controllers.cwf1.routes.EnterUTRController.onPageLoad(userAnswersId, CheckMode)

    "must list an outstanding follow-up answer so that Check your answers can show it" in {
      val rows = CheckYourAnswersSummary.personalDetailsRows(outstanding).value.rows

      rows.map(_.key.content.asHtml.toString) must contain("cwf1.enterUTR.checkYourAnswersLabel")
    }

    "must give the page of an outstanding follow-up answer when follow-up answers are required" in {
      CheckYourAnswersSummary.personalDetailsRows(outstanding, requireFollowUpAnswers = true).left.value mustBe utrPage
    }

    "must give the page of a missing mandatory answer whether or not follow-up answers are required" in {
      val namePage = controllers.cwf1.routes.NameController.onPageLoad(userAnswersId, CheckMode)

      CheckYourAnswersSummary.personalDetailsRows(complete.delete(NamePage)).left.value mustBe namePage
      CheckYourAnswersSummary
        .personalDetailsRows(complete.delete(NamePage), requireFollowUpAnswers = true)
        .left
        .value mustBe namePage
    }
  }
}
