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

package views.cwf1

import base.SpecBase
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{Key, SummaryList, SummaryListRow, Value}
import views.html.cwf1.CheckYourAnswersView

class CheckYourAnswersViewSpec extends SpecBase with GuiceOneAppPerSuite {

  lazy val view: CheckYourAnswersView = app.injector.instanceOf[CheckYourAnswersView]
  private val request                 = FakeRequest()
  val msgs                            = messages(app)

  private val summaryList = SummaryList(
    rows = Seq(
      SummaryListRow(
        key = Key(Text("Test key")),
        value = Value(Text("Test value"))
      )
    )
  )

  private val doc = Jsoup.parse(
    view(
      journeyId = "123",
      agentDetailsSummary = summaryList,
      personalDetailsSummary = summaryList,
      businessDetailsSummary = summaryList,
      businessActivitySummary = summaryList
    )(request, msgs).body
  )

  "CheckYourAnswersView" - {
    "render the page title and main heading" in {
      doc.title() must include(msgs("cwf1.checkYourAnswers.title"))
      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe msgs("cwf1.checkYourAnswers.heading")
    }

    "render all section headings" in {
      doc.select("h1").text() mustBe msgs("cwf1.checkYourAnswers.heading")

      doc.select("h2").get(0).text() mustBe msgs("cwf1.checkYourAnswers.agentDetails")
      doc.select("h2").get(1).text() mustBe msgs("cwf1.checkYourAnswers.personalDetails")
      doc.select("h2").get(2).text() mustBe msgs("cwf1.checkYourAnswers.businessDetails")
      doc.select("h2").get(3).text() mustBe msgs("cwf1.checkYourAnswers.businessActivity")
    }

    "render all summary lists" in {
      doc.text() must include("Test key")
      doc.text() must include("Test value")
    }

    "must render the continue button" in {
      doc.select("button").text() mustEqual msgs("site.continue")
    }
  }
}
