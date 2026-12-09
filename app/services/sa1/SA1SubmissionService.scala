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

package services.sa1

import connectors.IFormSubmissionConnector
import models.sa1.SA1Submission
import models.{IFormAcknowledgement, IFormSubmissionError}
import services.IFormsPayloadBuilder
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.http.{HeaderCarrier, SessionId}

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class SA1SubmissionService @Inject() (
  builder: IFormsPayloadBuilder,
  iFormSubmissionConnector: IFormSubmissionConnector
)(implicit ec: ExecutionContext) {
  private val Checked       = "true"
  private val DateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

  def submit(submission: SA1Submission, credentialId: String, affinityGroup: AffinityGroup)(implicit
    hc: HeaderCarrier
  ): Future[Either[IFormSubmissionError, IFormAcknowledgement]] =
    hc.sessionId match
      case None                       => Future.failed(new IllegalStateException("No session ID available for SA1 submission"))
      case Some(SessionId(sessionId)) =>
        Future
          .fromTry(builder.build("SA1", sessionId, credentialId, affinityGroup, dataItems(submission)))
          .flatMap(iFormSubmissionConnector.submit)

  private def dataItems(submission: SA1Submission): Seq[(String, String)] = {
    val address                                     = submission.address
    val line2                                       = address.line2.trim
    val town                                        = trimmedNonEmpty(address.town)
    val addressItems: Seq[(String, Option[String])] =
      if (line2.nonEmpty)
        Seq("address14" -> Some(address.line1.trim), "address15" -> Some(line2), "address16" -> town)
      else
        Seq("address14" -> Some(address.line1.trim), "address15" -> town)

    val reasons                                    = submission.reasons
    val reasonItems: Seq[(String, Option[String])] =
      checkboxWithDate("checkbox123", "date24", reasons.companyDirectorSince) ++
        checkboxWithDate("checkbox125", "date26", reasons.dateLandPropertyUk) ++
        checkboxWithDate("checkbox127", "date28", reasons.taxableForeignIncomeDate) ++
        checkboxWithDate("checkbox129", "date30", reasons.dateAnnualIncome) ++
        checkboxWithDate("checkbox133", "date34", reasons.untaxedIncomeNotInPayeStartDate) ++
        checkboxWithDate("checkbox136", "date37", reasons.highIncomeChildBenefitDate) ++
        checkboxWithDate("checkbox138", "date39", reasons.dateCapitalGainsTax) ++
        Seq(
          "text440" -> trimmedNonEmpty(reasons.otherReason),
          "date41"  -> reasons.otherReasonAppliesSince.map(formatDate)
        )

    val items: Seq[(String, Option[String])] =
      Seq(
        "name3"             -> Some(submission.lastName.trim),
        "name4"             -> Some(submission.firstName.trim),
        "name5"             -> trimmedNonEmpty(submission.previousLastName),
        "date6"             -> submission.dateLastNameChanged.map(formatDate),
        "nino17"            -> trimmedNonEmpty(submission.niNumber.map(_.replaceAll("\\s", ""))),
        "text49"            -> trimmedNonEmpty(submission.niNoReason),
        "dateOfBirth10"     -> Some(formatDate(submission.dob)),
        "postcode17"        -> Some(address.postcode.trim),
        "dateCR8414"        -> Some(formatDate(submission.moveToAddressOn)),
        "telephoneNumber18" -> Some(submission.phone.trim),
        "emailAddress19"    -> Some(submission.email.trim),
        "text546"           -> trimmedNonEmpty(submission.personCompletingForm),
        "checkbox145"       -> Some(Checked)
      ) ++ addressItems ++ reasonItems

    items.collect { case (name, Some(value)) => name -> value }
  }

  private def checkboxWithDate(
    checkbox: String,
    dateField: String,
    date: Option[LocalDate]
  ): Seq[(String, Option[String])] =
    date.toSeq.flatMap(d => Seq(checkbox -> Some(Checked), dateField -> Some(formatDate(d))))

  private def trimmedNonEmpty(value: Option[String]): Option[String] = value.map(_.trim).filter(_.nonEmpty)

  private def formatDate(date: LocalDate): String = date.format(DateFormatter)
}
