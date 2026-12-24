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

package pages.cwf1

import base.SpecBase
import models.address.{AddressDetails, ConfirmedAddress}
import pages.{BusinessAddressPage, HomeAddressPage}

class IsBusinessAddressSameAsHomeAddressPageSpec extends SpecBase {

  private val homeAddress =
    ConfirmedAddress(AddressDetails(Seq("1 Home Street")), auditRef = "home-audit-reference")

  private val businessAddress =
    ConfirmedAddress(AddressDetails(Seq("1 Business Street")), auditRef = "business-audit-reference")

  "IsBusinessAddressSameAsHomeAddressPage" - {
    "cleanup" - {
      "must copy HomeAddressPage to BusinessAddressPage when Yes is selected and a home address exists" in {
        val userAnswers = emptyUserAnswers
          .set(HomeAddressPage, homeAddress)
          .success
          .value
          .set(BusinessAddressPage, businessAddress)
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, true)
          .success
          .value

        updatedUserAnswers.get(BusinessAddressPage) mustBe Some(homeAddress)
      }

      "must leave BusinessAddressPage unchanged when Yes is selected and no home address exists" in {
        val userAnswers = emptyUserAnswers
          .set(BusinessAddressPage, businessAddress)
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, true)
          .success
          .value

        updatedUserAnswers.get(BusinessAddressPage) mustBe Some(businessAddress)
      }

      "must remove BusinessAddressPage when No is selected" in {
        val userAnswers = emptyUserAnswers
          .set(BusinessAddressPage, businessAddress)
          .success
          .value

        val updatedUserAnswers = userAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, false)
          .success
          .value

        updatedUserAnswers.get(BusinessAddressPage) mustBe None
      }

      "must do nothing when No is selected and BusinessAddressPage is not present" in {
        val userAnswers = emptyUserAnswers

        val updatedUserAnswers = userAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, false)
          .success
          .value

        updatedUserAnswers.get(BusinessAddressPage) mustBe None
      }

      "must delegate to super cleanup when value is None" in {

        val userAnswers =
          emptyUserAnswers
            .set(BusinessAddressPage, businessAddress)
            .success
            .value

        val result =
          IsBusinessAddressSameAsHomeAddressPage
            .cleanup(None, userAnswers)
            .success
            .value

        result mustBe userAnswers
      }
    }
  }
}
