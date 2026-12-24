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

import models.UserAnswers
import models.address.AddressDetails
import models.cwf1.BusinessActivities
import pages.{BusinessAddressPage, HomeAddressPage, PersonOrFirmAddressPage}
import pages.cwf1.*

import java.time.LocalDate
import utils.DateTimeFormats.forIFormsDataItem

final case class BusinessInfo(
  name: Option[String],
  typeOfWork: String,
  startedOn: LocalDate,
  activities: Set[BusinessActivities],
  address: AddressDetails,
  parentEntityName: Option[String],
  parentEntityAddress: Option[AddressDetails]
) {
  def toIFormsDataItems: Seq[(String, String)] =
    name.map("name43" -> _).toSeq ++
      Seq(
        "text544" -> typeOfWork,
        "date45"  -> startedOn.format(forIFormsDataItem)
      ) ++
      activityDataItems ++
      addressDataItems ++
      parentEntityName.map("name57" -> _).toSeq ++
      parentEntityAddressDataItems

  private def activityDataItems = {
    val checkboxNos = 146 to 153
    checkboxNos
      .zip(BusinessActivities.values)
      .collect {
        case (no, activity) if activities contains activity =>
          s"checkbox$no" -> "true"
      }
  }

  private def addressDataItems =
    val names        = Seq("address52", "address53", "address54")
    val values       = address.lines ++ address.town.toSeq
    val initPairs    = names zip values
    val postcodePair = address.postcode.map("postcode55" -> _)
    initPairs ++ postcodePair.toSeq

  private def parentEntityAddressDataItems =
    parentEntityAddress match
      case Some(address) =>
        val names        = Seq("address58", "address59", "address60")
        val values       = address.lines ++ address.town.toSeq
        val initPairs    = names zip values
        val postcodePair = address.postcode.map("postcode61" -> _)
        initPairs ++ postcodePair.toSeq
      case None          => Seq.empty
}
object BusinessInfo {

  def get(ua: UserAnswers): Either[String, BusinessInfo] =
    for
      name                <- getName(ua)
      typeOfWork          <- ua.getEither(SelfEmployedWorkPage)
      startedOn           <- ua.getEither(SelfEmploymentStartDatePage)
      activities          <- ua.getEither(BusinessActivitiesPage)
      address             <- getAddress(ua)
      parentEntityName    <- getParentEntityName(ua)
      parentEntityAddress <- getParentEntityAddress(ua)
    yield apply(name, typeOfWork, startedOn, activities, address, parentEntityName, parentEntityAddress)

  private def getName(ua: UserAnswers) =
    ua
      .getEither(DoYouHaveABusinessNamePage)
      .flatMap { hasName =>
        if hasName then ua.getEither(BusinessNamePage).map(Some.apply) else Right(None)
      }

  private def getAddress(ua: UserAnswers) =
    ua
      .getEither(IsBusinessAddressSameAsHomeAddressPage)
      .flatMap { areAddressesSame =>
        val addressPage = if areAddressesSame then HomeAddressPage else BusinessAddressPage
        ua.getEither(addressPage).map(_.address)
      }

  private def getParentEntityName(ua: UserAnswers) =
    ua
      .getEither(DoYouWorkForAnotherPersonOrFirmPage)
      .flatMap { worksForAnotherEntity =>
        if worksForAnotherEntity then ua.getEither(PersonOrFirmNamePage).map(Some.apply) else Right(None)
      }

  private def getParentEntityAddress(ua: UserAnswers) =
    ua
      .getEither(DoYouWorkForAnotherPersonOrFirmPage)
      .flatMap { worksForAnotherEntity =>
        if worksForAnotherEntity
        then ua.getEither(PersonOrFirmAddressPage).map(answer => Some(answer.address))
        else Right(None)
      }
}
