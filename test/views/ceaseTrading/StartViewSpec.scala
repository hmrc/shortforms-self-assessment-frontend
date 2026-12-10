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

import org.jsoup.Jsoup
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.test.FakeRequest
import play.api.test.Helpers.stubMessages
import views.html.ceaseTrading.StartView

class StartViewSpec extends AnyWordSpec with Matchers with GuiceOneAppPerSuite {

  private val view    = app.injector.instanceOf[StartView]
  private val request = FakeRequest()
  private val msgs    = stubMessages()

  private def document = Jsoup.parse(view()(request, msgs).body)

  "Start view" should {

    "render the page title and main heading" in {
      val doc = document

      doc.title() must include(msgs("ceaseTrading.start.title"))
      doc.select("span.govuk-caption-l").text() mustBe msgs("site.sa.caption")
      doc.select("h1").size() mustBe 1
      doc.select("h1").text() mustBe msgs("ceaseTrading.start.heading")
    }

    "render the introductory content" in {
      val doc = document

      doc.select("p.govuk-body").eachText().toArray.toSeq must contain(
        msgs("ceaseTrading.start.intro")
      )
    }

    "render the reasons for using the service" in {
      val doc = document

      val listItems = doc.select("ul").first().select("li").eachText().toArray.toSeq

      Seq(
        "ceaseTrading.start.reasons.stopEmployment",
        "ceaseTrading.start.reasons.closeBusiness",
        "ceaseTrading.start.reasons.neverEmployed"
      ).map(msgs(_)).foreach { message =>
        listItems must contain(message)
      }

      listItems.size mustBe 3
    }

    "render the when to use service and tax return information" in {
      val doc        = document
      val paragraphs = doc.select("p.govuk-body").eachText().toArray.toSeq

      paragraphs must contain(msgs("ceaseTrading.start.p.whenToUseService"))
      paragraphs must contain(msgs("ceaseTrading.start.p.taxReturn"))
    }

    "render the agents section" in {
      val doc = document

      doc.select("h2").eachText().toArray.toSeq must contain(
        msgs("ceaseTrading.start.agents.heading")
      )

      doc.select("p.govuk-body").eachText().toArray.toSeq must contain(
        msgs("ceaseTrading.start.agents.content")
      )
    }

    "render the what you need section" in {
      val doc = document

      doc.select("h2").eachText().toArray.toSeq must contain(
        msgs("ceaseTrading.start.whatYouNeed.heading")
      )

      doc.select("p.govuk-body").eachText().toArray.toSeq must contain(
        msgs("ceaseTrading.start.whatYouNeed.intro")
      )

      val listItems = doc.select("ul").get(1).select("li").eachText().toArray.toSeq

      Seq(
        "ceaseTrading.start.whatYouNeed.nino",
        "ceaseTrading.start.whatYouNeed.utr"
      ).map(msgs(_)).foreach { message =>
        listItems must contain(message)
      }

      listItems.size mustBe 2
    }

    "render the save form content" in {
      val doc = document

      doc.select("p.govuk-body").eachText().toArray.toSeq must contain(
        msgs("ceaseTrading.start.save.form")
      )
    }

    "render the Start button inside the form with the correct action" in {
      val doc  = document
      val form = doc.select("form")

      form.size() mustBe 1
      form.attr("action") mustBe
        controllers.ceaseTrading.routes.StartController.onSubmit().url

      form.select("button").size() mustBe 1
      form.select("button").text() mustBe msgs("site.start")
    }
  }
}
