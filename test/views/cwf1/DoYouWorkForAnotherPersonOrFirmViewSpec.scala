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
import forms.cwf1.DoYouWorkForAnotherPersonOrFirmFormProvider
import models.{CheckMode, NormalMode}
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import views.html.cwf1.DoYouWorkForAnotherPersonOrFirmView

class DoYouWorkForAnotherPersonOrFirmViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private val formProvider = new DoYouWorkForAnotherPersonOrFirmFormProvider()
  private val form         = formProvider()
  private val view         = app.injector.instanceOf[DoYouWorkForAnotherPersonOrFirmView]
  private val request      = FakeRequest()
  private val msgs         = messages(app)

  "DoYouWorkForAnotherPersonOrFirmView" - {
    "must render the page title and main heading" in {

      val doc =
        Jsoup.parse(
          view(form, userAnswersId, NormalMode)(request, msgs).body
        )

      doc.title() mustEqual "Do you work for another person or firm? - Registering for Self Assessment - GOV.UK"

      doc.select("h1").size() mustEqual 1
      doc.select("h1").text() mustEqual "Do you work for another person or firm?"
    }

    "must render unselected yes and no radio buttons" in {

      val doc =
        Jsoup.parse(
          view(form, userAnswersId, NormalMode)(request, msgs).body
        )

      doc.select("input[type=radio]").size() mustEqual 2
      doc.select("input[type=radio][checked]").size() mustEqual 0

      doc.getElementById("value").attr("value") mustEqual "true"
      doc.select("label[for=value]").text() mustEqual "Yes"
      doc.getElementById("value-2").attr("value") mustEqual "false"
      doc.select("label[for=value-2]").text() mustEqual "No"
    }

    "must pre-select the saved answer" in {

      val doc =
        Jsoup.parse(
          view(form.fill(false), userAnswersId, CheckMode)(request, msgs).body
        )

      doc.select("input[type=radio][checked]").attr("value") mustEqual "false"
    }

    "must render the continue button and submit to the route for the mode" in {

      val doc =
        Jsoup.parse(
          view(form, userAnswersId, CheckMode)(request, msgs).body
        )

      doc.select("button").text() mustEqual "Continue"
      doc.select("form").attr("action") mustEqual
        controllers.cwf1.routes.DoYouWorkForAnotherPersonOrFirmController.onSubmit(userAnswersId, CheckMode).url
    }

    "must render the error summary and message when no option is selected" in {

      val formWithErrors =
        form.bind(Map("value" -> ""))

      val doc =
        Jsoup.parse(
          view(formWithErrors, userAnswersId, NormalMode)(request, msgs).body
        )

      doc.title()                               must startWith("Error:")
      doc.select(".govuk-error-summary__title").text() mustEqual "There is a problem"
      doc.select(".govuk-error-summary__list a").text() mustEqual "Select Yes if you work for another person or firm"
      doc.select(".govuk-error-summary__list a").attr("href") mustEqual "#value"
      doc.select(".govuk-error-message").text() must include("Select Yes if you work for another person or firm")
    }
  }
}
