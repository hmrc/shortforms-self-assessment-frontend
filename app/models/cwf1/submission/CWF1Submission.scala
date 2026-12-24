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
import models.cwf1.AgentDetails
import pages.AgentAddressPage
import pages.cwf1.*
import utils.DateTimeFormats.forIFormsDataItem

import java.time.LocalDate

final case class CWF1Submission(
  personalInfo: PersonalInfo,
  businessInfo: BusinessInfo,
  agentDetailsOpt: Option[AgentDetails],
  agentAddressOpt: Option[AddressDetails],
  submitterFullName: String,
  submitterCapacity: String
) {
  def toIFormsDataItems(date: LocalDate): Seq[(String, String)] =
    personalInfo.toIFormsDataItems ++
      businessInfo.toIFormsDataItems ++
      agentDetailsDataItems ++
      agentAddressDataItems ++
      Seq(
        "name89"      -> submitterFullName,
        "text690"     -> submitterCapacity,
        "checkbox192" -> "true",
        "date93"      -> date.format(forIFormsDataItem)
      )

  private def agentDetailsDataItems =
    agentDetailsOpt match
      case Some(details) =>
        val agentNamePair = "name80" -> details.fullName
        val clientRefPair = details.clientReference.map("text186" -> _)
        agentNamePair +: clientRefPair.toSeq
      case None          => Seq.empty

  private def agentAddressDataItems =
    agentAddressOpt match
      case Some(address) =>
        val names        = Seq("address81", "address82", "address83")
        val values       = address.lines ++ address.town.toSeq
        val initPairs    = names zip values
        val postcodePair = address.postcode.map("address84" -> _)
        initPairs ++ postcodePair.toSeq
      case None          => Seq.empty
}
object CWF1Submission {

  def get(ua: UserAnswers, submitterFullName: String, submitterCapacity: String): Either[String, CWF1Submission] =
    for
      personalInfo    <- PersonalInfo.get(ua)
      businessInfo    <- BusinessInfo.get(ua)
      isAgent         <- ua.getEither(AreYouAnAgentPage)
      agentDetailsOpt <- if isAgent then getAgentDetails(ua).map(Some.apply) else Right(None)
      agentAddressOpt <- if isAgent then getAgentAddress(ua).map(Some.apply) else Right(None)
    yield apply(
      personalInfo,
      businessInfo,
      agentDetailsOpt,
      agentAddressOpt,
      submitterFullName,
      submitterCapacity
    )

  private def getAgentDetails(ua: UserAnswers) = ua.getEither(AgentDetailsPage)

  private def getAgentAddress(ua: UserAnswers) = ua.getEither(AgentAddressPage).map(_.address)
}
