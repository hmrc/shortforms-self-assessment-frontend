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

package base

import models.address.{AddressDetails, ConfirmedAddress, Country}
import models.cwf1.{BusinessActivities, Name}
import models.{ContactDetails, JourneyType, UserAnswers}
import pages.{EnterNiNumberPage, HomeAddressPage}
import pages.cwf1.*

import java.time.LocalDate

object Cwf1UserAnswersFixtures {

  val confirmedAddress: ConfirmedAddress = ConfirmedAddress(
    address = AddressDetails(
      lines = Seq("1 Main Street", "Flat 2"),
      town = Some("London"),
      postcode = Some("SW1A 1AA"),
      country = Some(Country("GB", "United Kingdom"))
    ),
    auditRef = "audit-ref-1"
  )

  /** Every question answered, with each screener question answered so that no follow-up question is needed. */
  def completeAnswers(journeyId: String, userId: String): UserAnswers =
    UserAnswers(journeyId, userId, JourneyType.CWF1ST)
      .set(AreYouAnAgentPage, false)
      .get
      .set(EnterNiNumberPage, "AB123456C")
      .get
      .set(HaveYouRegisteredForSelfAssessmentPage, false)
      .get
      .set(NamePage, Name("Jane", "Doe"))
      .get
      .set(DoYouHaveAPreviousLastNamePage, false)
      .get
      .set(DateOfBirthPage, LocalDate.of(1980, 1, 2))
      .get
      .set(ContactDetailsPage, ContactDetails("jane.doe@example.com", "07123456789"))
      .get
      .set(HomeAddressPage, confirmedAddress)
      .get
      .set(MoveAddressPage, LocalDate.of(2010, 4, 6))
      .get
      .set(AreYouUkResidentPage, true)
      .get
      .set(DoYouHaveABusinessNamePage, false)
      .get
      .set(SelfEmployedWorkPage, "Graphic designer")
      .get
      .set(SelfEmploymentStartDatePage, LocalDate.of(2024, 4, 1))
      .get
      .set(BusinessActivitiesPage, Set[BusinessActivities](BusinessActivities.Other))
      .get
      .set(IsBusinessAddressSameAsHomeAddressPage, true)
      .get
      .set(DoYouWorkForAnotherPersonOrFirmPage, false)
      .get
}
