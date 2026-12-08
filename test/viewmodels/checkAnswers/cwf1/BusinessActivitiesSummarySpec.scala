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
import models.cwf1.BusinessActivities
import models.CheckMode
import org.scalatest.LoneElement.convertToCollectionLoneElementWrapper
import pages.cwf1.BusinessActivitiesPage
import play.api.test.Helpers.stubMessages

class BusinessActivitiesSummarySpec extends SpecBase {

  private val msgs = stubMessages()

  "BusinessActivitiesSummary" - {

    "must return a row with Enter information link when the answer has not been provided" in {
      val userAnswers = emptyUserAnswers

      val row = BusinessActivitiesSummary.row(userAnswers)(msgs).value

      row.key.content.asHtml.toString() mustEqual "cwf1.businessActivities.checkYourAnswersLabel"

      val contentString = row.value.content.asHtml.toString()
      contentString must include("site.enterInformation")
      contentString must include(
        controllers.cwf1.routes.BusinessActivitiesController
          .onPageLoad(userAnswers.id, CheckMode)
          .url
      )
    }

    "must return a populated row when the previous last name answer exists" in {
      val businessActivities: Set[BusinessActivities] = Set(BusinessActivities.Director, BusinessActivities.Examiner)

      val userAnswers =
        emptyUserAnswers
          .set(BusinessActivitiesPage, businessActivities)
          .success
          .value

      val row =
        BusinessActivitiesSummary.row(userAnswers)(msgs).value

      val contentItem = row.value.content.asHtml.toString

      contentItem must include(msgs("cwf1.businessActivities.director"))
      contentItem must include(msgs("cwf1.businessActivities.examiner"))

      val actionItem = row.actions.value.items.loneElement

      actionItem.content.asHtml.toString must include(msgs("site.change"))

      val expectedUrl =
        controllers.cwf1.routes.BusinessActivitiesController
          .onPageLoad(userAnswersId, CheckMode)
          .url
      actionItem.href mustBe expectedUrl

    }
  }
}
