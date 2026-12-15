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

package viewmodels.checkAnswers.ceaseTrading

import base.SpecBase
import models.CheckMode
import models.ContactDetails
import pages.ceaseTrading.ContactDetailsPage
import org.scalatest.LoneElement.convertToCollectionLoneElementWrapper
import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import play.api.test.Helpers.stubMessages

class ContactDetailsSummarySpec extends SpecBase {

  private given Messages = stubMessages()

  "ContactDetailsSummary" - {

    "must return no rows when answers do not exist" in {
      val rows =
        ContactDetailsSummary.rows(emptyUserAnswers)

      rows mustBe empty
    }

    "must return two rows with two action items when answers exist" in {
      val contactDetails = ContactDetails(
        emailAddress = "name@example.com",
        phoneNumber = "+44 1234567890"
      )

      val userAnswers =
        emptyUserAnswers
          .set(ContactDetailsPage, contactDetails)
          .success
          .value

      val rows =
        ContactDetailsSummary.rows(userAnswers).value

      rows must have size 2

      rows.head.value.content mustBe Text("name@example.com")
      rows(1).value.content mustBe Text("+44 1234567890")

      val expectedUrl =
        controllers.ceaseTrading.routes.ContactDetailsController
          .onPageLoad(userAnswersId, CheckMode)
          .url

      val actionItem1 = rows.head.actions.value.items.loneElement

      actionItem1.href mustBe expectedUrl
      actionItem1.content.toString must include("site.change")
      actionItem1.visuallyHiddenText.value mustBe
        "ceaseTrading.contactDetails.emailAddress.change.hidden"
      actionItem1.attributes("id") mustBe "contact-details-email-address"

      val actionItem2 = rows(1).actions.value.items.loneElement

      actionItem2.href mustBe expectedUrl
      actionItem2.content.toString must include("site.change")
      actionItem2.visuallyHiddenText.value mustBe
        "ceaseTrading.contactDetails.phoneNumber.change.hidden"
      actionItem2.attributes("id") mustBe "contact-details-phone-number"
    }
  }
}
