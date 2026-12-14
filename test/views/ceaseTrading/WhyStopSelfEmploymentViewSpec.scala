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

import forms.ceaseTrading.WhyStopSelfEmploymentFormProvider
import models.ceaseTrading.WhyStopSelfEmployment
import models.NormalMode
import org.jsoup.Jsoup
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.stubMessages
import views.html.ceaseTrading.WhyStopSelfEmploymentView

class WhyStopSelfEmploymentViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view      = app.injector.instanceOf[WhyStopSelfEmploymentView]
  private val request   = FakeRequest()
  private val msgs      = stubMessages()
  private val journeyId = "test-journey-id"

  private val form = new WhyStopSelfEmploymentFormProvider()[WhyStopSelfEmployment]()

  private def document = Jsoup.parse(view(form, journeyId, NormalMode)(request, msgs).body)

  "WhyStopSelfEmployment view" should {

    "render the page title and heading" in {
      val doc = document

      doc.title() must include(msgs("ceaseTrading.whyStopSelfEmployment.title"))

      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe
        msgs("ceaseTrading.whyStopSelfEmployment.heading")
    }

    "render the two radio options" in {
      val doc = document

      val radioItems = doc.select("input[type=radio]")

      radioItems.size() mustBe 2

      radioItems.get(0).attr("value") mustBe
        WhyStopSelfEmployment.NoLongerSelfEmployed.toString

      radioItems.get(1).attr("value") mustBe
        WhyStopSelfEmployment.NeverBeenSelfEmployed.toString

      doc.select("label").eachText().toArray.toSeq must contain allOf (
        msgs("ceaseTrading.whyStopSelfEmployment.radio.noLongerSelfEmployed"),
        msgs("ceaseTrading.whyStopSelfEmployment.radio.neverBeenSelfEmployed")
      )
    }

    "render the form with the correct action" in {
      val doc = document

      val form = doc.select("form")

      form.size() mustBe 1
      form.attr("action") mustBe
        controllers.ceaseTrading.routes.WhyStopSelfEmploymentController
          .onSubmit(journeyId, NormalMode)
          .url
    }

    "render the Continue button" in {
      val doc = document

      doc.select("button").size() mustBe 1
      doc.select("button").text() mustBe msgs("site.continue")
    }

    "render the error summary when the form contains errors" in {
      val invalidForm = form.bind(Map("value" -> ""))

      val doc = Jsoup.parse(
        view(invalidForm, journeyId, NormalMode)(request, msgs).body
      )

      doc.select(".govuk-error-summary").size() mustBe 1
    }

    "not render the error summary when the form has no errors" in {
      val doc = document

      doc.select(".govuk-error-summary").size() mustBe 0
    }

    "render the NoLongerSelfEmployed radio option as checked when the form is filled" in {
      val filledForm = form.fill(WhyStopSelfEmployment.NoLongerSelfEmployed)

      val doc = Jsoup.parse(
        view(filledForm, journeyId, NormalMode)(request, msgs).body
      )

      doc
        .select(
          s"input[type=radio][value=${WhyStopSelfEmployment.NoLongerSelfEmployed}]"
        )
        .hasAttr("checked") mustBe true

      doc
        .select(
          s"input[type=radio][value=${WhyStopSelfEmployment.NeverBeenSelfEmployed}]"
        )
        .hasAttr("checked") mustBe false
    }

    "render the NeverBeenSelfEmployed radio option as checked when the form is filled" in {
      val filledForm = form.fill(WhyStopSelfEmployment.NeverBeenSelfEmployed)

      val doc = Jsoup.parse(
        view(filledForm, journeyId, NormalMode)(request, msgs).body
      )

      doc
        .select(
          s"input[type=radio][value=${WhyStopSelfEmployment.NeverBeenSelfEmployed}]"
        )
        .hasAttr("checked") mustBe true

      doc
        .select(
          s"input[type=radio][value=${WhyStopSelfEmployment.NoLongerSelfEmployed}]"
        )
        .hasAttr("checked") mustBe false
    }
  }
}
