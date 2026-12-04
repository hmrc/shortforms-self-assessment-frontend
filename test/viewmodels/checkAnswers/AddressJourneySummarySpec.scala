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

package viewmodels.checkAnswers

import base.SpecBase
import models.address.{AddressDetails, ConfirmedAddress}
import org.scalatest.LoneElement
import pages.AddressPage
import play.api.test.Helpers.stubMessages

class AddressJourneySummarySpec extends SpecBase with LoneElement {

  private val msgs = stubMessages()

  "AddressJourneySummary" - {

    "must return no rows when address answer does not exist" in {
      val result = AddressJourneySummary.row(emptyUserAnswers, AddressPage)(msgs)

      result mustBe empty
    }

    "must return no rows when lines is empty" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq.empty,
          town = Some("London"),
          postcode = Some("SW1A 2AA")
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(AddressPage, confirmedAddress)
          .success
          .value

      val result = AddressJourneySummary.row(userAnswers, AddressPage)(msgs)

      result mustBe empty
    }

    "must return no rows when lines array has less than 2 elements" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Address 1"),
          town = Some("London"),
          postcode = Some("SW1A 2AA")
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(AddressPage, confirmedAddress)
          .success
          .value

      val result = AddressJourneySummary.row(userAnswers, AddressPage)(msgs)

      result mustBe empty
    }

    "must return no rows when postcode is None" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq.empty,
          town = Some("London"),
          postcode = None
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(AddressPage, confirmedAddress)
          .success
          .value

      val result = AddressJourneySummary.row(userAnswers, AddressPage)(msgs)

      result mustBe empty
    }

    "must return one row when address answer exists" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("10 Downing Street", "Address 2"),
          town = Some("London"),
          postcode = Some("SW1A 2AA")
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(AddressPage, confirmedAddress)
          .success
          .value

      val result = AddressJourneySummary.row(userAnswers, AddressPage)(msgs).value

      val addressContent = result.value.content.asHtml.toString

      addressContent must include("10 Downing Street")
      addressContent must include("Address 2")
      addressContent must include("London")
      addressContent must include("SW1A 2AA")

      result.key.content.asHtml.toString must include(
        msgs("sa1.address.checkYourAnswersLabel")
      )

      val actionItem = result.actions.value.items.loneElement

      actionItem.href mustBe
        controllers.sa1.routes.AddressLookupController.change(userAnswersId).url

      actionItem.content.asHtml.toString must include(
        msgs("site.change")
      )

      actionItem.visuallyHiddenText.value mustBe
        msgs("sa1.address.change.hidden")

      actionItem.attributes("id") must include("address")

    }

    "must HTML-escape address display lines" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("<b>10 Downing Street</b>", "London & Westminster"),
          postcode = Some("SW1A 2AA")
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(AddressPage, confirmedAddress)
          .success
          .value

      val result = AddressJourneySummary.row(userAnswers, AddressPage)(msgs).value

      val addressContent = result.value.content.asHtml.toString

      addressContent must include("&lt;b&gt;10 Downing Street&lt;/b&gt;")
      addressContent must include("London &amp; Westminster")
    }
  }
}
