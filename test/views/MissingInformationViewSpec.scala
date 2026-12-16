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

package views

import base.SpecBase
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import views.html.MissingInformationView

class MissingInformationViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private lazy val view            = app.injector.instanceOf[MissingInformationView]
  private val msgs                 = messages(app)
  private val givenCheckAnswersUrl = "/cwf1/check-answers/journey-id-123"
  private val doc                  = Jsoup.parse(view(givenCheckAnswersUrl)(FakeRequest(), msgs).body)

  "MissingInformationView" - {

    "render the page title and main heading" in {
      doc.title() must include("Some information is missing")
      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe "Some information is missing"
    }

    "render the guidance" in {
      val paragraphs = doc.select("main p").eachText().toArray.toSeq

      paragraphs must contain("There is missing information that you need to complete before you can continue.")
      paragraphs must contain("Make sure all the information is entered on the Check your answers page.")
    }

    "render a link back to Check your answers" in {
      val link = doc.select("#return-to-check-your-answers")

      link.text() mustBe "Return to Check your answers page"
      link.attr("href") mustBe givenCheckAnswersUrl
    }

    "render a back link" in {
      doc.select(".govuk-back-link").size() mustBe 1
    }
  }
}
