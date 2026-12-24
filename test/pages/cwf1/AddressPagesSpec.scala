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
import models.address.{AddressDetails, ConfirmedAddress, Country}
import pages.{BusinessAddressPage, HomeAddressPage}

class AddressPagesSpec extends SpecBase {

  private val homeAddress = ConfirmedAddress(
    AddressDetails(Seq("1 Home Address"), town = Some("Paris"), country = Some(Country("FR", "France"))),
    auditRef = "manual-audit"
  )

  private val businessAddress = ConfirmedAddress(
    AddressDetails(Seq("1 Business Address"), town = Some("Paris"), country = Some(Country("FR", "France"))),
    auditRef = "manual-audit"
  )

  "HomeAddressPage" - {
    "cleanup" - {
      "must update BusinessAddressPage when IsBusinessAddressSameAsHomeAddressPage is true" in {
        val userAnswers = emptyUserAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, true)
          .success
          .value
          .set(HomeAddressPage, homeAddress)
          .success
          .value

        userAnswers.get(BusinessAddressPage) mustBe Some(homeAddress)
      }

      "must update BusinessAddressPage when HomeAddressPage is changed and IsBusinessAddressSameAsHomeAddressPage is true" in {
        val originalHomeAddress = ConfirmedAddress(
          AddressDetails(
            Seq("Old Home Address", "Line 2"),
            town = Some("Paris"),
            country = Some(Country("FR", "France"))
          ),
          "audit-ref"
        )

        val updatedHomeAddress = ConfirmedAddress(
          AddressDetails(
            Seq("New Home Address", "Line 2"),
            town = Some("Paris"),
            country = Some(Country("FR", "France"))
          ),
          "audit-ref"
        )

        val userAnswers = emptyUserAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, true)
          .success
          .value
          .set(HomeAddressPage, originalHomeAddress)
          .success
          .value
          .set(HomeAddressPage, updatedHomeAddress)
          .success
          .value

        userAnswers.get(BusinessAddressPage) mustBe Some(updatedHomeAddress)
      }

      "must overwrite an existing BusinessAddressPage when IsBusinessAddressSameAsHomeAddressPage is true" in {
        val userAnswers = emptyUserAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, true)
          .success
          .value
          .set(BusinessAddressPage, businessAddress)
          .success
          .value
          .set(HomeAddressPage, homeAddress)
          .success
          .value

        userAnswers.get(BusinessAddressPage) mustBe Some(homeAddress)
      }

      "must not update BusinessAddressPage when IsBusinessAddressSameAsHomeAddressPage is false" in {
        val userAnswers = emptyUserAnswers
          .set(IsBusinessAddressSameAsHomeAddressPage, false)
          .success
          .value
          .set(BusinessAddressPage, businessAddress)
          .success
          .value
          .set(HomeAddressPage, homeAddress)
          .success
          .value

        userAnswers.get(BusinessAddressPage) mustBe Some(businessAddress)
      }

      "must preserve an existing BusinessAddressPage when IsBusinessAddressSameAsHomeAddressPage is not set" in {
        val userAnswers = emptyUserAnswers
          .set(BusinessAddressPage, businessAddress)
          .success
          .value
          .set(HomeAddressPage, homeAddress)
          .success
          .value

        userAnswers.get(BusinessAddressPage) mustBe Some(businessAddress)
      }

      "must handle None value" in {
        val userAnswers = emptyUserAnswers

        val result =
          HomeAddressPage.cleanup(None, userAnswers).success.value

        result mustBe userAnswers
      }
    }
  }
}
