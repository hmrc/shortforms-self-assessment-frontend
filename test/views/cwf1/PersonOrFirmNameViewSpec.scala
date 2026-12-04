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
import forms.cwf1.PersonOrFirmNameFormProvider
import models.{CheckMode, NormalMode}
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Messages, MessagesApi}
import play.api.test.FakeRequest
import views.html.cwf1.PersonOrFirmNameView

class PersonOrFirmNameViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private val request        = FakeRequest()
  private val msgs: Messages = app.injector.instanceOf[MessagesApi].preferred(request)
  private val view           = app.injector.instanceOf[PersonOrFirmNameView]
  private val form           = new PersonOrFirmNameFormProvider()()
  private val heading        = "What is the name of the person or firm?"
  private val title          = s"$heading - Registering for Self Assessment - GOV.UK"

  "PersonOrFirmNameView" - {
    "must render the title and heading" in {
      val doc = Jsoup.parse(view(form, userAnswersId, NormalMode)(request, msgs).body)

      doc.title() mustBe title
      doc.select("h1").text() mustBe heading
    }

    "must render an enabled name input labelled by the heading and a continue button" in {
      val doc = Jsoup.parse(view(form, userAnswersId, NormalMode)(request, msgs).body)

      doc.select("input#value").size() mustBe 1
      doc.select("input#value").hasAttr("disabled") mustBe false
      doc.select("h1 label[for=value]").text() mustBe heading
      doc.select("button.govuk-button").text() mustBe "Continue"
    }

    "must render a back link" in {
      val doc = Jsoup.parse(view(form, userAnswersId, NormalMode)(request, msgs).body)

      doc.select(".govuk-back-link").text() mustBe "Back"
    }

    "must post to the route for the given mode" in {
      val normalDoc = Jsoup.parse(view(form, userAnswersId, NormalMode)(request, msgs).body)
      val checkDoc  = Jsoup.parse(view(form, userAnswersId, CheckMode)(request, msgs).body)

      normalDoc.select("form").attr("action") mustBe
        s"/self-assessment-forms/cwf1/person-firm-name/$userAnswersId"
      checkDoc.select("form").attr("action") mustBe
        s"/self-assessment-forms/cwf1/person-firm-name/change/$userAnswersId"
    }

    "must pre-fill the input from the supplied form" in {
      val doc = Jsoup.parse(view(form.fill("Acme Ltd"), userAnswersId, NormalMode)(request, msgs).body)

      doc.select("input#value").attr("value") mustBe "Acme Ltd"
    }

    Seq(
      ("is not entered", "", "Enter the name of the person or firm business name"),
      ("is too long", "A" * 101, "The name of the person or firm must be 100 characters or less"),
      (
        "has invalid characters",
        "Acme & Sons",
        "The name of the person or firm can only contain letters, numbers, hyphens and apostrophes"
      )
    ).foreach { case (scenario, value, expectedError) =>
      s"must show the error summary and inline error when the name $scenario" in {
        val doc = Jsoup.parse(view(form.bind(Map("value" -> value)), userAnswersId, NormalMode)(request, msgs).body)

        doc.title() mustBe s"Error: $title"
        doc.select(".govuk-error-summary__title").text() mustBe "There is a problem"
        doc.select(".govuk-error-summary__list a").text() mustBe expectedError
        doc.select(".govuk-error-summary__list a").attr("href") mustBe "#value"
        doc.select("#value-error").text() mustBe s"Error: $expectedError"
      }
    }
  }
}
