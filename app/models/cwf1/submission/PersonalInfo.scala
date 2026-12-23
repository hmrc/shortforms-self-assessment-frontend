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

package models.cwf1.submission

import models.address.AddressDetails
import models.{ContactDetails, UserAnswers}
import pages.cwf1.*
import pages.{EnterNiNumberPage, EnterUTRPage, HomeAddressPage, PreviousHomeAddressPage}
import utils.DateTimeFormats.forIFormsDataItem

import java.time.LocalDate

final case class PersonalInfo(
  niNumber: String,
  utrIfSaRegistered: Option[String],
  firstName: String,
  lastName: String,
  prevLastName: Option[String],
  dateOfBirth: LocalDate,
  address: AddressDetails,
  dateMovedToAddress: LocalDate,
  prevAddressOpt: Option[AddressDetails],
  contactDetails: ContactDetails,
  countryOfOrigin: CountryOfOrigin
) {
  def toIFormsDataItems: Seq[(String, String)] = Seq(
    "nino19" -> niNumber
  ) ++ saUtrDataItems ++ Seq(
    "name16" -> firstName,
    "name17" -> lastName
  ) ++ prevLastNameDataItems ++ Seq(
    "dateOfBirth19" -> dateOfBirth.format(forIFormsDataItem)
  ) ++ addressDataItems ++ Seq(
    "dateCR8414"        -> dateMovedToAddress.format(forIFormsDataItem),
    "telephoneNumber28" -> contactDetails.phoneNumber,
    "emailAddress29"    -> contactDetails.emailAddress
  ) ++ prevAddressDataItems ++
    countryOfOriginDataItems

  private def saUtrDataItems =
    utrIfSaRegistered match
      case Some(utr) => Seq("checkbox111" -> "true", "utr14" -> utr)
      case None      => Seq("checkbox112" -> "true")

  private def prevLastNameDataItems =
    prevLastName.toSeq.map("name18" -> _)

  private def addressDataItems =
    val names        = Seq("address24", "address25", "address26")
    val values       = address.lines ++ address.town.toSeq
    val initPairs    = names zip values
    val postcodePair = address.postcode.map("postcode27" -> _)
    initPairs ++ postcodePair.toSeq

  private def prevAddressDataItems =
    prevAddressOpt match
      case Some(prevAddress) =>
        val names        = Seq("address31", "address32", "address33")
        val values       = prevAddress.lines ++ prevAddress.town.toSeq
        val initPairs    = names zip values
        val postcodePair = prevAddress.postcode.map("postcode34" -> _)
        initPairs ++ postcodePair.toSeq
      case None              => Seq.empty

  private def countryOfOriginDataItems =
    countryOfOrigin match
      case CountryOfOrigin.UkResident    => Seq("checkbox137" -> "true")
      case CountryOfOrigin.CameFromEu    => Seq("checkbox136" -> "true", "checkbox139" -> "true")
      case CountryOfOrigin.FromOutsideEu => Seq("checkbox136" -> "true", "checkbox140" -> "true")
}
object PersonalInfo {
  def get(ua: UserAnswers): Either[String, PersonalInfo] =
    for
      niNumber           <- ua.getEither(EnterNiNumberPage)
      utrIfSaRegistered  <- getUtr(ua)
      name               <- ua.getEither(NamePage)
      prevLastName       <- getPrevLastName(ua)
      dob                <- ua.getEither(DateOfBirthPage)
      address            <- ua.getEither(HomeAddressPage)
      dateMovedToAddress <- ua.getEither(MoveAddressPage)
      contactDetails     <- ua.getEither(ContactDetailsPage)
      countryOfOrigin    <- CountryOfOrigin.get(ua)
    yield apply(
      niNumber,
      utrIfSaRegistered,
      name.firstName,
      name.lastName,
      prevLastName,
      dob,
      address.address,
      dateMovedToAddress,
      ua.get(PreviousHomeAddressPage).map(_.address),
      contactDetails,
      countryOfOrigin
    )

  private def getUtr(ua: UserAnswers) =
    ua
      .getEither(HaveYouRegisteredForSelfAssessmentPage)
      .flatMap { isRegisteredForSa =>
        if isRegisteredForSa then ua.getEither(EnterUTRPage).map(Some.apply) else Right(None)
      }

  private def getPrevLastName(ua: UserAnswers) =
    ua
      .getEither(DoYouHaveAPreviousLastNamePage)
      .flatMap { hasPrevLastName =>
        if hasPrevLastName then ua.getEither(EnterPreviousLastNamePage).map(Some.apply) else Right(None)
      }
}
