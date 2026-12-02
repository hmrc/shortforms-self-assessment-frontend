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
import models.cwf1.Declaration
import pages.cwf1.DeclarationPage
import play.api.i18n.Messages

class DeclarationSummarySpec extends SpecBase {
  private given Messages = play.api.test.Helpers.stubMessages()

  "DeclarationSummary" - {
    "must return no rows when answers do not exist" in {
      val rows =
        DeclarationSummary.rows(emptyUserAnswers)

      rows mustBe empty
    }

    "must return two rows when answers exist" in {
      val declaration = Declaration(
        fullName = "scott",
        capacity = "agent"
      )

      val userAnswers =
        emptyUserAnswers
          .set(DeclarationPage, declaration)
          .success
          .value

      val rows =
        DeclarationSummary.rows(userAnswers)

      rows must have size 2

      rows.head.value.content.toString must include("scott")
      rows(1).value.content.toString   must include("agent")

      val expectedUrl =
        controllers.cwf1.routes.DeclarationController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      rows.head.actions.value.items.head.href mustBe expectedUrl
      rows(1).actions.value.items.head.href mustBe expectedUrl

      val actionItem1 = rows.head.actions.value.items

      actionItem1.head.content.toString must include("site.change")
      actionItem1.head.visuallyHiddenText.value mustBe "cwf1.declaration.fullName.change.hidden"
      actionItem1.head.attributes("id") mustBe "declaration-fullName"

      val actionItem2 = rows(1).actions.value.items

      actionItem2.head.content.toString must include("site.change")
      actionItem2.head.visuallyHiddenText.value mustBe "cwf1.declaration.capacity.change.hidden"
      actionItem2.head.attributes("id") mustBe "declaration-capacity"
    }
  }
}
