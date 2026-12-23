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
import pages.PersonOrFirmAddressPage

class DoYouWorkForAnotherPersonOrFirmPageSpec extends SpecBase {

  private val personOrFirmName = "Test Firm Ltd"

  private val personOrFirmAddress =
    ConfirmedAddress(
      AddressDetails(Seq("1 Test Street")),
      auditRef = "audit-reference"
    )

  private val answersWithPersonOrFirmDetails =
    emptyUserAnswers
      .set(PersonOrFirmNamePage, personOrFirmName)
      .success
      .value
      .set(PersonOrFirmAddressPage, personOrFirmAddress)
      .success
      .value

  "DoYouWorkForAnotherPersonOrFirmPage" - {
    "cleanup" - {
      "must remove the person or firm name and address when No is selected" in {
        val updatedUserAnswers =
          answersWithPersonOrFirmDetails
            .set(DoYouWorkForAnotherPersonOrFirmPage, false)
            .success
            .value

        updatedUserAnswers.get(DoYouWorkForAnotherPersonOrFirmPage) mustBe Some(false)
        updatedUserAnswers.get(PersonOrFirmNamePage) mustBe None
        updatedUserAnswers.get(PersonOrFirmAddressPage) mustBe None
      }

      "must keep the person or firm name and address when Yes is selected" in {
        val updatedUserAnswers =
          answersWithPersonOrFirmDetails
            .set(DoYouWorkForAnotherPersonOrFirmPage, true)
            .success
            .value

        updatedUserAnswers.get(PersonOrFirmNamePage) mustBe Some(personOrFirmName)
        updatedUserAnswers.get(PersonOrFirmAddressPage) mustBe Some(personOrFirmAddress)
      }

      "must succeed when No is selected and there are no person or firm details to remove" in {
        val updatedUserAnswers =
          emptyUserAnswers
            .set(DoYouWorkForAnotherPersonOrFirmPage, false)
            .success
            .value

        updatedUserAnswers.get(DoYouWorkForAnotherPersonOrFirmPage) mustBe Some(false)
        updatedUserAnswers.get(PersonOrFirmNamePage) mustBe None
        updatedUserAnswers.get(PersonOrFirmAddressPage) mustBe None
      }
    }
  }
}
