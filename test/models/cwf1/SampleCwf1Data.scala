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

package models.cwf1

import models.JourneyType.CWF1ST
import models.UserAnswers
import models.address.{AddressDetails, ConfirmedAddress}
import models.cwf1.BusinessActivities.Director
import models.cwf1.submission.CountryOfOrigin.{FromOutsideEu, UkResident}
import models.cwf1.submission.{BusinessInfo, CWF1Submission, PersonalInfo}
import org.scalatest.TryValues
import pages.cwf1.*
import pages.{EnterNiNumberPage, cwf1}
import play.api.libs.json.{Json, Writes}
import queries.Settable

import java.time.LocalDate

trait SampleCwf1Data extends TryValues {

  private val emptyAddress = AddressDetails(lines = Seq.empty)

  val sampleContactDetails = ContactDetails(
    emailAddress = "jane@marple.co.uk",
    phoneNumber = "01234567890"
  )

  val samplePersonalInfo = PersonalInfo(
    niNumber = "AA123456A",
    utrIfSaRegistered = None,
    firstName = "Jane",
    lastName = "Marple",
    prevLastName = None,
    dateOfBirth = LocalDate parse "1895-01-01",
    address = emptyAddress,
    dateMovedToAddress = LocalDate parse "1905-01-01",
    prevAddressOpt = None,
    contactDetails = sampleContactDetails,
    countryOfOrigin = UkResident
  )

  val sampleBusinessInfo = BusinessInfo(
    name = None,
    activities = Set(Director),
    address = emptyAddress,
    parentEntityAddress = None
  )

  val sampleCwf1Submission = CWF1Submission(
    samplePersonalInfo,
    sampleBusinessInfo,
    agentDetailsOpt = None,
    agentAddressOpt = None,
    submitterFullName = "Jane Marple",
    submitterCapacity = "Business Owner"
  )

  val emptyCwf1Answers = UserAnswers(
    "user-answers-id-123",
    "user-id-456",
    CWF1ST
  )

  private def buildAddress(details: AddressDetails) = ConfirmedAddress(details, "some-audit-ref")

  extension (ua: UserAnswers) {
    def add(personalInfo: PersonalInfo): UserAnswers =
      val data = Json.obj(
        EnterNiNumberPage.toString                      -> personalInfo.niNumber,
        HaveYouRegisteredForSelfAssessmentPage.toString -> personalInfo.utrIfSaRegistered.isDefined,
        EnterUTRPage.toString                           -> personalInfo.utrIfSaRegistered,
        NamePage.toString                               -> Name(personalInfo.firstName, personalInfo.lastName),
        DoYouHaveAPreviousLastNamePage.toString         -> personalInfo.prevLastName.isDefined,
        EnterPreviousLastNamePage.toString              -> personalInfo.prevLastName,
        DateOfBirthPage.toString                        -> personalInfo.dateOfBirth,
        HomeAddressPage.toString                        -> buildAddress(personalInfo.address),
        MoveAddressPage.toString                        -> personalInfo.dateMovedToAddress,
        PreviousHomeAddressPage.toString                -> personalInfo.prevAddressOpt.map(buildAddress),
        AreYouUkResidentPage.toString                   -> (personalInfo.countryOfOrigin == UkResident),
        ContactDetailsPage.toString                     -> personalInfo.contactDetails,
        HaveYouComeFromNonEuCountryPage.toString        -> (personalInfo.countryOfOrigin == FromOutsideEu)
      )
      ua.copy(data = ua.data ++ data)

    def add(businessInfo: BusinessInfo): UserAnswers =
      val data = Json.obj(
        DoYouHaveABusinessNamePage.toString             -> businessInfo.name.isDefined,
        BusinessNamePage.toString                       -> businessInfo.name,
        BusinessActivitiesPage.toString                 -> businessInfo.activities,
        IsBusinessAddressSameAsHomeAddressPage.toString -> false,
        BusinessAddressPage.toString                    -> buildAddress(businessInfo.address),
        DoYouWorkForAnotherPersonOrFirmPage.toString    -> businessInfo.parentEntityAddress.isDefined,
        PersonOrFirmAddressPage.toString                -> businessInfo.parentEntityAddress.map(buildAddress)
      )
      ua.copy(data = ua.data ++ data)

    def setOrFail[A: Writes](page: Settable[A], value: A): UserAnswers = ua.set(page, value).success.value
  }
}

object SampleCwf1Data extends SampleCwf1Data
