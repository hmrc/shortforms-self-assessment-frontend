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

import models.ServiceProps
import org.jsoup.Jsoup
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.stubMessages
import views.html.LeaveFormView

class LeaveFormViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val service = ServiceProps(
    "Self Assessment",
    "/self-assessment-forms/sa1/start",
    "/self-assessment-forms/sa1/leave-form"
  )

  private val msgs    = stubMessages()
  private val view    = app.injector.instanceOf[LeaveFormView]
  private val request = FakeRequest()

  "LeaveFormView" should {

    "render the page title and heading" in {
      val doc = Jsoup.parse(view(service)(request, msgs).body)

      doc.title() must include(msgs("ceaseTrading.leave.form.title"))
      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe msgs("ceaseTrading.leave.form.title")
    }

    "render the description" in {
      val doc = Jsoup.parse(view(service)(request, msgs).body)

      doc.select(".govuk-panel__body p").text() mustBe
        msgs("ceaseTrading.leave.form.description")
    }

    "render the Continue link with the journey start page as fallback" in {
      val doc          = Jsoup.parse(view(service)(request, msgs).body)
      val continueLink = doc.select(".govuk-panel__actions a.govuk-button")

      continueLink.size() mustBe 1
      continueLink.attr("href") mustBe service.landingPage
      continueLink.attr("data-module") mustBe "hmrc-back-link"
      continueLink.text() mustBe msgs("ceaseTrading.leave.form.continue")
    }

    "render the start link with the service landing page URL" in {
      val doc       = Jsoup.parse(view(service)(request, msgs).body)
      val startLink = doc.select(".govuk-panel__actions a.govuk-link")

      startLink.size() mustBe 1
      startLink.attr("href") mustBe service.landingPage
      startLink.text() mustBe msgs("ceaseTrading.leave.form.start")
    }

    "render the interruption panel" in {
      val doc = Jsoup.parse(view(service)(request, msgs).body)

      doc.select(".govuk-panel.govuk-panel--interruption").size() mustBe 1
      doc.select(".govuk-panel__actions .govuk-button-group").size() mustBe 1
    }
  }
}
