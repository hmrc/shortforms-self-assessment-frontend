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

package views.ceaseTrading

import base.SpecBase
import forms.ceaseTrading.TradeFormProvider
import models.NormalMode
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.stubMessages
import views.html.ceaseTrading.TradeView

class TradeViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private val msgs         = stubMessages()
  private val view         = app.injector.instanceOf[TradeView]
  private val formProvider = new TradeFormProvider()
  private val form         = formProvider()
  private val journeyId    = "test-journey-id"

  "TradeView" - {

    "must render the title and heading" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.title() must include(msgs("ceaseTrading.trade.title"))
      doc.select("h1").text() mustBe msgs("ceaseTrading.trade.heading")
    }

    "must render the trade input" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("input#value").size() mustBe 1
      doc.select("label[for=value]").text() mustBe msgs("ceaseTrading.trade.heading")
    }

    "must render the hint text" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select(".govuk-hint").text() mustBe msgs("ceaseTrading.trade.hint")
    }

    "must pre-fill the input from the supplied form" in {
      val trade      = "Selling goods and services"
      val filledForm = form.fill(trade)

      val doc = Jsoup.parse(view(filledForm, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("input#value").attr("value") mustBe trade
    }

    "must show an error summary and error message when the form has errors" in {
      val invalidForm = form.bind(Map("value" -> ""))

      val doc = Jsoup.parse(view(invalidForm, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select(".govuk-error-summary").size() mustBe 1
      doc.select(".govuk-error-message").text() must include(
        msgs("ceaseTrading.trade.error.required")
      )
    }

    "must render the continue button" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("button.govuk-button").text() mustBe msgs("site.continue")
    }
  }
}
