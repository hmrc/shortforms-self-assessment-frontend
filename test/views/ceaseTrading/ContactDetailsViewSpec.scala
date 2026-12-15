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
import forms.ceaseTrading.ContactDetailsFormProvider
import models.{ContactDetails, NormalMode}
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.stubMessages
import views.html.ceaseTrading.ContactDetailsView

class ContactDetailsViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private val msgs         = stubMessages()
  private val view         = app.injector.instanceOf[ContactDetailsView]
  private val formProvider = new ContactDetailsFormProvider()
  private val form         = formProvider()
  private val journeyId    = "test-journey-id"

  "ContactDetailsView" - {

    "must render the title and heading" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.title() must include(msgs("ceaseTrading.contactDetails.title"))
      doc.select("h1").text() mustBe msgs("ceaseTrading.contactDetails.heading")
    }

    "must render the email address input" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("input#emailAddress").size() mustBe 1
      doc.select("label[for=emailAddress]").text() mustBe
        msgs("ceaseTrading.contactDetails.emailAddress")
    }

    "must render the phone number input" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("input#phoneNumber").size() mustBe 1
      doc.select("label[for=phoneNumber]").text() mustBe
        msgs("ceaseTrading.contactDetails.phoneNumber")
    }

    "must render the phone number hint" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("#phoneNumber-hint").text() mustBe
        msgs("ceaseTrading.contactDetails.phoneNumber.hint")
    }

    "must pre-fill the inputs from the supplied form" in {
      val emailAddress = "name@example.com"
      val phoneNumber  = "0746689076"

      val filledForm = form.fill(
        ContactDetails(emailAddress, phoneNumber)
      )

      val doc = Jsoup.parse(view(filledForm, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("input#emailAddress").attr("value") mustBe emailAddress
      doc.select("input#phoneNumber").attr("value") mustBe phoneNumber
    }

    "must show an error summary and error messages when the form has errors" in {
      val invalidForm = form.bind(
        Map(
          "emailAddress" -> "",
          "phoneNumber"  -> ""
        )
      )

      val doc = Jsoup.parse(view(invalidForm, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select(".govuk-error-summary").size() mustBe 1
      doc.select(".govuk-error-message").size() mustBe 2
    }

    "must render the continue button" in {
      val doc = Jsoup.parse(view(form, journeyId, NormalMode)(FakeRequest(), msgs).body)

      doc.select("button.govuk-button").text() mustBe msgs("site.continue")
    }
  }
}
