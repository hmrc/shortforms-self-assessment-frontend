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

import base.SpecBase
import models.CheckMode
import models.cwf1.AgentDetails
import pages.cwf1.{AgentDetailsPage, AreYouAnAgentPage}
import play.api.i18n.Messages

class AgentDetailsSummarySpec extends SpecBase {
  private given Messages = play.api.test.Helpers.stubMessages()

  "AgentDetailsSummary" - {
    "must return a row with Enter information link when agent's details do not exist" in {
      val userAnswers = emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

      val result =
        AgentDetailsSummary.rows(userAnswers).value

      result.head.key.content.asHtml.toString() mustEqual "cwf1.agentDetails.fullName.checkYourAnswersLabel"
      result(1).key.content.asHtml.toString() mustEqual "cwf1.agentDetails.clientReference.checkYourAnswersLabel"

      val contentString = result.head.value.content.asHtml.toString()
      contentString must include("site.enterInformation")
      contentString must include(
        controllers.cwf1.routes.AgentDetailsController
          .onPageLoad(userAnswers.id, CheckMode)
          .url
      )
    }

    "must return no rows when user is not an agent" in {
      val userAnswers = emptyUserAnswers
        .set(AreYouAnAgentPage, false)
        .success
        .value

      val result =
        AgentDetailsSummary.rows(userAnswers).value

      result mustBe empty
    }

    "must return two rows when agent's details exist and user is an agent" in {
      val agentsDetails = AgentDetails(fullName = "Name", clientReference = Some("12345667"))
      val userAnswers   = emptyUserAnswers
        .set(AreYouAnAgentPage, true)
        .success
        .value
        .set(AgentDetailsPage, agentsDetails)
        .success
        .value

      val result =
        AgentDetailsSummary.rows(userAnswers).value

      result must have size 2

      result.head.key.content.asHtml.toString() mustEqual "cwf1.agentDetails.fullName.checkYourAnswersLabel"
      result(1).key.content.asHtml.toString() mustEqual "cwf1.agentDetails.clientReference.checkYourAnswersLabel"

      result(1).value.content.toString   must include("12345667")
      result.head.value.content.toString must include("Name")

      val expectedUrl =
        controllers.cwf1.routes.AgentDetailsController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      result.head.actions.value.items.head.href mustBe expectedUrl
      result(1).actions.value.items.head.href mustBe expectedUrl
    }

    "must return two rows with Enter information link when only agent's full name exists and user is an agent" in {
      val agentsDetails = AgentDetails(fullName = "Name", clientReference = None)
      val userAnswers   = emptyUserAnswers
        .set(AreYouAnAgentPage, true)
        .success
        .value
        .set(AgentDetailsPage, agentsDetails)
        .success
        .value

      val result =
        AgentDetailsSummary.rows(userAnswers).value

      result must have size 2

      result.head.key.content.asHtml.toString() mustEqual "cwf1.agentDetails.fullName.checkYourAnswersLabel"
      result(1).key.content.asHtml.toString() mustEqual "cwf1.agentDetails.clientReference.checkYourAnswersLabel"

      result.head.value.content.toString must include("Name")
      result(1).value.content.toString   must include("site.enterInformation")
      result(1).value.content.toString   must include(
        controllers.cwf1.routes.AgentDetailsController
          .onPageLoad(userAnswers.id, CheckMode)
          .url
      )

      val expectedUrl =
        controllers.cwf1.routes.AgentDetailsController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      result.head.actions.value.items.head.href mustBe expectedUrl
    }
  }
}
