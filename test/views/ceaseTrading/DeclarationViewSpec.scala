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
import forms.ceaseTrading.DeclarationFormProvider
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import views.html.ceaseTrading.DeclarationView

class DeclarationViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private lazy val msgs    = messages(app)
  private lazy val view    = app.injector.instanceOf[DeclarationView]
  private lazy val form    = app.injector.instanceOf[DeclarationFormProvider].apply()
  private lazy val request = FakeRequest()

  private def document = Jsoup.parse(view(form, userAnswersId)(request, msgs).body)

  "DeclarationView" - {
    "must render the page title and heading" in {
      val doc = document

      doc.title() must include(msgs("ceaseTrading.declaration.title"))

      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe
        msgs("ceaseTrading.declaration.heading")
    }

    "must render page content" in {
      val doc = document

      doc.select("p").text() must include(msgs("ceaseTrading.declaration.p1"))
      doc.select("p").text() must include(msgs("ceaseTrading.declaration.p2"))

      doc.select("label[for=fullName]").text() mustBe msgs("ceaseTrading.declaration.fullName")
      doc.select("input#fullName").attr("autocomplete") mustBe "off"

      doc.select("label[for=capacity]").text() mustBe msgs("ceaseTrading.declaration.capacity")
      doc.select("input#capacity").attr("autocomplete") mustBe "off"

      doc.select("button").text() must include(msgs("ceaseTrading.declaration.continueAndSubmit"))
    }

    "show the error summary and field error when the name is too long" in {
      val invalidForm = form.bind(Map("fullName" -> "A" * 51))
      val doc         = Jsoup.parse(view(invalidForm, userAnswersId)(FakeRequest(), msgs).body)

      doc.select(".govuk-error-summary").size() mustBe 1
      doc.select(".govuk-error-summary__title").text() mustBe msgs("error.summary.title")
      doc.select(".govuk-error-message").text() must include(msgs("ceaseTrading.declaration.error.fullName.invalid"))
      doc.select(".govuk-error-summary__list a").attr("href") mustBe "#fullName"
      doc.select("input#fullName").attr("value") mustBe "A" * 51
    }
  }
}
