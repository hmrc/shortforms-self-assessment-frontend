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
import pages.PreviousHomeAddressPage

import java.time.LocalDate

class MoveAddressPageSpec extends SpecBase {

  private val moveDateMoreThanThreeYearsAgo =
    LocalDate.now().minusYears(4)

  private val moveDateWithinThreeYears =
    LocalDate.now().minusYears(2)

  private val moveDateExactlyThreeYearsAgo =
    LocalDate.now().minusYears(3)

  private val previousHomeAddress =
    ConfirmedAddress(
      AddressDetails(Seq("1 Previous Street")),
      auditRef = "audit-reference"
    )

  private val answersWithPreviousAddress =
    emptyUserAnswers
      .set(PreviousHomeAddressPage, previousHomeAddress)
      .success
      .value

  "MoveAddressPage" - {
    "cleanup" - {
      "must remove the previous home address when the move date is more than three years ago" in {
        val updatedUserAnswers =
          answersWithPreviousAddress
            .set(MoveAddressPage, moveDateMoreThanThreeYearsAgo)
            .success
            .value

        updatedUserAnswers.get(MoveAddressPage) mustBe Some(moveDateMoreThanThreeYearsAgo)
        updatedUserAnswers.get(PreviousHomeAddressPage) mustBe None
      }

      "must keep the previous home address when the move date is within the last three years" in {
        val updatedUserAnswers =
          answersWithPreviousAddress
            .set(MoveAddressPage, moveDateWithinThreeYears)
            .success
            .value

        updatedUserAnswers.get(PreviousHomeAddressPage) mustBe Some(previousHomeAddress)
      }

      "must keep the previous home address when the move date is exactly three years ago" in {
        val updatedUserAnswers =
          answersWithPreviousAddress
            .set(MoveAddressPage, moveDateExactlyThreeYearsAgo)
            .success
            .value

        updatedUserAnswers.get(MoveAddressPage) mustBe Some(moveDateExactlyThreeYearsAgo)
        updatedUserAnswers.get(PreviousHomeAddressPage) mustBe Some(previousHomeAddress)
      }

      "must succeed when there is no previous home address to remove" in {
        val updatedUserAnswers =
          emptyUserAnswers
            .set(MoveAddressPage, moveDateMoreThanThreeYearsAgo)
            .success
            .value

        updatedUserAnswers.get(MoveAddressPage) mustBe Some(moveDateMoreThanThreeYearsAgo)
        updatedUserAnswers.get(PreviousHomeAddressPage) mustBe None
      }
    }
  }
}
