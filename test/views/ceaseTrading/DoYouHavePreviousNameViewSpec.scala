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
import forms.ceaseTrading.DoYouHavePreviousNameFormProvider
import models.NormalMode
import org.jsoup.Jsoup
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.stubMessages
import views.html.ceaseTrading.DoYouHavePreviousNameView

class DoYouHavePreviousNameViewSpec extends SpecBase with GuiceOneAppPerSuite {

  private val view    = app.injector.instanceOf[DoYouHavePreviousNameView]
  private val request = FakeRequest()
  private val msgs    = stubMessages()
  private val form    = new DoYouHavePreviousNameFormProvider()()

  private def document = Jsoup.parse(view(form, userAnswersId, NormalMode)(request, msgs).body)

  "DoYouHavePreviousNameView" - {

    "render the page title and heading" in {
      val doc = document

      doc.title() must include(msgs("ceaseTrading.doYouHavePreviousName.title"))

      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe
        msgs("ceaseTrading.doYouHavePreviousName.heading")
    }

    "render the Yes and No radio options" in {
      val doc = document

      val radioItems = doc.select("input[type=radio]")

      radioItems.size() mustBe 2

      radioItems.get(0).attr("value") mustBe "true"
      radioItems.get(1).attr("value") mustBe "false"

      doc.select("label").eachText().toArray.toSeq must contain allOf (
        msgs("site.yes"),
        msgs("site.no")
      )
    }

    "render the form with the correct action" in {
      val doc = document

      val form = doc.select("form")

      form.size() mustBe 1
      form.attr("action") mustBe
        controllers.ceaseTrading.routes.DoYouHavePreviousNameController
          .onSubmit(userAnswersId, NormalMode)
          .url

      form.attr("autocomplete") mustBe "off"
    }

    "render the Continue button" in {
      val doc = document

      doc.select("button").size() mustBe 1
      doc.select("button").text() mustBe msgs("site.continue")
    }

    "render the error summary when the form contains errors" in {
      val invalidForm = form.bind(Map("value" -> ""))

      val doc = Jsoup.parse(
        view(invalidForm, userAnswersId, NormalMode)(request, msgs).body
      )

      doc.select(".govuk-error-summary").size() mustBe 1
    }

    "not render the error summary when the form has no errors" in {
      val doc = document

      doc.select(".govuk-error-summary").size() mustBe 0
    }

    "render the Yes radio option as checked when the form is filled with true" in {
      val filledForm = form.fill(true)

      val doc = Jsoup.parse(
        view(filledForm, userAnswersId, NormalMode)(request, msgs).body
      )

      doc.select("input[type=radio][value=true]").hasAttr("checked") mustBe true
      doc.select("input[type=radio][value=false]").hasAttr("checked") mustBe false
    }

    "render the No radio option as checked when the form is filled with false" in {
      val filledForm = form.fill(false)

      val doc = Jsoup.parse(
        view(filledForm, userAnswersId, NormalMode)(request, msgs).body
      )

      doc.select("input[type=radio][value=false]").hasAttr("checked") mustBe true
      doc.select("input[type=radio][value=true]").hasAttr("checked") mustBe false
    }
  }

}
