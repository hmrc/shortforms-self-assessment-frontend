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
import models.cwf1.AddressType
import org.scalatest.LoneElement
import pages.{AddressPage, AgentAddressPage, BusinessAddressPage, HomeAddressPage, PersonOrFirmAddressPage, PreviousHomeAddressPage}
import pages.cwf1.*
import play.api.test.Helpers.stubMessages

import java.time.LocalDate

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

    "must return no rows when postcode contains only whitespace" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Address 1", "Address 2"),
          town = Some("London"),
          postcode = Some("   ")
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

    "must return no rows when postcode is empty" in {
      val confirmedAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Address 1", "Address 2"),
          town = Some("London"),
          postcode = Some("")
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

    Seq(
      (
        AgentAddressPage,
        "cwf1.agentAddress.checkYourAnswersLabel",
        "cwf1.agentAddress.change.hidden",
        "agent-address",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Agent, userAnswersId).url
      ),
      (
        HomeAddressPage,
        "cwf1.homeAddress.checkYourAnswersLabel",
        "cwf1.homeAddress.change.hidden",
        "home-address",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Home, userAnswersId).url
      ),
      (
        PreviousHomeAddressPage,
        "cwf1.previousHomeAddress.checkYourAnswersLabel",
        "cwf1.previousHomeAddress.change.hidden",
        "previous-home-address",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PreviousHome, userAnswersId).url
      ),
      (
        BusinessAddressPage,
        "cwf1.businessAddress.checkYourAnswersLabel",
        "cwf1.businessAddress.change.hidden",
        "business-address",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Business, userAnswersId).url
      ),
      (
        PersonOrFirmAddressPage,
        "cwf1.personOrFirmAddress.checkYourAnswersLabel",
        "cwf1.personOrFirmAddress.change.hidden",
        "person-or-firm-address",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PersonOrFirm, userAnswersId).url
      )
    ).foreach { case (page, labelKey, hiddenTextKey, expectedId, expectedUrl) =>
      s"must generate the correct row for $page" in {

        val confirmedAddress = ConfirmedAddress(
          address = AddressDetails(
            lines = Seq("Address 1", "Address 2"),
            town = Some("London"),
            postcode = Some("SW1A 2AA")
          ),
          auditRef = "audit-reference"
        )

        val userAnswers =
          emptyUserAnswers
            .set(page, confirmedAddress)
            .success
            .value

        val result =
          AddressJourneySummary.row(userAnswers, page)(msgs).value

        result.key.content.asHtml.toString must include(
          msgs(labelKey)
        )

        val actionItem =
          result.actions.value.items.loneElement

        actionItem.href mustBe expectedUrl

        actionItem.content.asHtml.toString must include(
          msgs("site.change")
        )

        actionItem.visuallyHiddenText.value mustBe
          msgs(hiddenTextKey)

        actionItem.attributes("id") must include(expectedId)
      }
    }

    "must return no rows when AgentAddress does not exist but user is not an agent" in {
      val userAnswers = emptyUserAnswers.set(AreYouAnAgentPage, false).success.value

      val result = AddressJourneySummary.row(userAnswers, AgentAddressPage)(msgs)

      result mustBe empty
    }

    "must return a row with Enter information link when AgentAddress does not exist and user is an agent" in {
      val userAnswers = emptyUserAnswers.set(AreYouAnAgentPage, true).success.value

      val result = AddressJourneySummary.row(userAnswers, AgentAddressPage)(msgs).value

      result.key.content.asHtml.toString() mustEqual "cwf1.agentAddress.checkYourAnswersLabel"

      val contentString = result.value.content.asHtml.toString()
      contentString must include("site.enterInformation")
      contentString must include(
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Agent, userAnswersId).url
      )
    }

    "must return a row with Enter information link when a required address is incomplete" in {
      val incompleteAddress = ConfirmedAddress(
        address = AddressDetails(lines = Seq("Address 1"), postcode = Some("SW1A 2AA")),
        auditRef = "audit-ref"
      )

      val userAnswers = emptyUserAnswers
        .update(AreYouAnAgentPage, true)
        .update(AgentAddressPage, incompleteAddress)

      val result = AddressJourneySummary.row(userAnswers, AgentAddressPage)(msgs).value

      val contentString = result.value.content.asHtml.toString()
      contentString must include("site.enterInformation")
      contentString must include(
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Agent, userAnswersId).url
      )
    }

    "must return a row with Enter information link when PersonOrFirmAddressPage does not exist but user does work for another" in {
      val userAnswers = emptyUserAnswers.set(DoYouWorkForAnotherPersonOrFirmPage, true).success.value

      val result = AddressJourneySummary.row(userAnswers, PersonOrFirmAddressPage)(msgs).value

      result.key.content.asHtml.toString() mustEqual "cwf1.personOrFirmAddress.checkYourAnswersLabel"

      val contentString = result.value.content.asHtml.toString()
      contentString must include("site.enterInformation")
      contentString must include(
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PersonOrFirm, userAnswersId).url
      )
    }

    "must return no rows when PersonOrFirmAddressPage does not exist and user doesn't work for another" in {
      val userAnswers = emptyUserAnswers.set(DoYouWorkForAnotherPersonOrFirmPage, false).success.value

      val result = AddressJourneySummary.row(userAnswers, PersonOrFirmAddressPage)(msgs)

      result mustBe empty
    }

    "must return a row with Enter information link when PreviousHomeAddress does not exist and move date is within last 3 years" in {
      val userAnswers =
        emptyUserAnswers
          .set(MoveAddressPage, LocalDate.now().minusYears(1))
          .success
          .value

      val result =
        AddressJourneySummary.row(userAnswers, PreviousHomeAddressPage)(msgs).value

      result.key.content.asHtml.toString must include(
        msgs("cwf1.previousHomeAddress.checkYourAnswersLabel")
      )

      result.key.content.asHtml.toString() mustEqual "cwf1.previousHomeAddress.checkYourAnswersLabel"

      val contentString = result.value.content.asHtml.toString()
      contentString must include("site.enterInformation")
      contentString must include(
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PreviousHome, userAnswersId).url
      )
    }

    "must return no row when PreviousHomeAddress does not exist and move date is more than 3 years ago" in {
      val userAnswers =
        emptyUserAnswers
          .set(MoveAddressPage, LocalDate.now().minusYears(4))
          .success
          .value

      val result =
        AddressJourneySummary.row(userAnswers, PreviousHomeAddressPage)(msgs)

      result mustBe empty
    }

    "must return row with home address as business address when business address is same as home address" in {
      val homeAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Home Line 1", "Home Line 2"),
          town = Some("London"),
          postcode = Some("SW1A 1AA")
        ),
        auditRef = "audit-reference"
      )

      val businessAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Business Line 1", "Business Line 2"),
          town = Some("Manchester"),
          postcode = Some("M1 1AA")
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(HomeAddressPage, homeAddress)
          .success
          .value
          .set(BusinessAddressPage, businessAddress)
          .success
          .value
          .set(IsBusinessAddressSameAsHomeAddressPage, true)
          .success
          .value

      val result =
        AddressJourneySummary.row(userAnswers, BusinessAddressPage)(msgs).value

      val addressContent = result.value.content.asHtml.toString

      addressContent must include("Home Line 1")
      addressContent must include("Home Line 2")

      addressContent must not include "Business Line 1"
      addressContent must not include "Business Line 2"

      addressContent must not include msgs("site.change")

      result.actions.value.items mustBe empty
    }

    "must return row with business address as business address when business address is not same as home address" in {
      val homeAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Home Line 1", "Home Line 2"),
          town = Some("London"),
          postcode = Some("SW1A 1AA")
        ),
        auditRef = "audit-reference"
      )

      val businessAddress = ConfirmedAddress(
        address = AddressDetails(
          lines = Seq("Business Line 1", "Business Line 2"),
          town = Some("Manchester"),
          postcode = Some("M1 1AA")
        ),
        auditRef = "audit-reference"
      )

      val userAnswers =
        emptyUserAnswers
          .set(HomeAddressPage, homeAddress)
          .success
          .value
          .set(IsBusinessAddressSameAsHomeAddressPage, false)
          .success
          .value
          .set(BusinessAddressPage, businessAddress)
          .success
          .value

      val result =
        AddressJourneySummary.row(userAnswers, BusinessAddressPage)(msgs).value

      val addressContent = result.value.content.asHtml.toString

      addressContent must include("Business Line 1")
      addressContent must include("Business Line 2")

      addressContent must not include "Home Line 1"
      addressContent must not include "Home Line 2"

      result.actions.value.items.loneElement.href mustBe
        controllers.cwf1.routes.AddressLookupController
          .change(AddressType.Business, userAnswersId)
          .url
    }

    "must return a row with Enter information link when is business address is not the same as home address and business address is not set" in {
      val userAnswers = emptyUserAnswers
        .set(IsBusinessAddressSameAsHomeAddressPage, false)
        .success
        .value

      val result =
        AddressJourneySummary.row(userAnswers, BusinessAddressPage)(msgs).value

      result.key.content.asHtml.toString must include(
        msgs("cwf1.businessAddress.checkYourAnswersLabel")
      )

      val contentString = result.value.content.asHtml.toString()

      contentString must include("site.enterInformation")

      contentString must include(
        controllers.cwf1.routes.AddressLookupController
          .change(AddressType.Business, userAnswersId)
          .url
      )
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
