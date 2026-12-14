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

package viewmodels.checkAnswers.ceaseTrading

import base.SpecBase
import models.CheckMode
import models.ceaseTrading.Name
import org.scalatest.LoneElement
import pages.ceaseTrading.NamePage
import play.api.test.Helpers.stubMessages

class NameSummarySpec extends SpecBase with LoneElement {

  private val msgs = stubMessages()

  "NameSummary" - {

    "must return no rows when name answers do not exist" in {
      val result = NameSummary.row(emptyUserAnswers)(msgs)

      result mustBe empty
    }

    "must return one row when both name answers exist" in {
      val name = Name("Jane", "Doe")

      val userAnswers =
        emptyUserAnswers
          .set(NamePage, name)
          .success
          .value

      val result = NameSummary.row(userAnswers)(msgs).value

      result.value.content.asHtml.toString must include("Jane Doe")

      val expectedUrl =
        controllers.ceaseTrading.routes.NameController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      val actionItem = result.actions.value.items.loneElement

      actionItem.href mustBe expectedUrl

      actionItem.visuallyHiddenText.value mustBe
        msgs("ceaseTrading.name.change.hidden")

      actionItem.attributes("id") must include("name")
    }

    "must escape the name so it is displayed as text" in {
      val name = Name("<b>Jane</b>", "Doe")

      val userAnswers =
        emptyUserAnswers
          .set(NamePage, name)
          .success
          .value

      val result = NameSummary.row(userAnswers)(msgs).value

      result.value.content.asHtml.toString must include("&lt;b&gt;Jane&lt;/b&gt;")
    }
  }
}
