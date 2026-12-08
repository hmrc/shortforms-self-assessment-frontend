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

package connectors

import config.Service
import models.{IFormAcknowledgement, IFormSubmissionError}
import play.api.libs.ws.DefaultBodyWritables.writeableOf_String
import play.api.{Configuration, Logging}
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps}

import javax.inject.{Inject, Singleton}
import scala.concurrent.duration.FiniteDuration
import scala.concurrent.{ExecutionContext, Future}
import scala.util.control.NonFatal

@Singleton
class IFormSubmissionConnector @Inject() (
  httpClient: HttpClientV2,
  configuration: Configuration
)(implicit ec: ExecutionContext)
    extends Logging {

  private val baseUrl         = configuration.get[Service]("microservice.services.iforms-submission").baseUrl
  private val readTimeout     = configuration.get[FiniteDuration]("microservice.services.iforms-submission.read-timeout")
  private val envelopeVersion = "1"

  def submit(xml: String): Future[Either[IFormSubmissionError, IFormAcknowledgement]] = {
    val url = url"$baseUrl/iforms-channel/form/nps-shortform-i/version/$envelopeVersion"
    httpClient
      .post(url)(HeaderCarrier())
      .transform(_.withRequestTimeout(readTimeout))
      .setHeader(
        "x-iform-envelope-version" -> envelopeVersion,
        "content-type"             -> "text/xml"
      )
      .withBody(xml)
      .execute[HttpResponse]
      .map { response =>
        if response.status == 200 then IFormAcknowledgement.fromEnvelope(response.body)
        else {
          logger.error(s"[IFormSubmissionConnector][submit] iForms returned ${response.status}: ${response.body}")
          Left(IFormSubmissionError.UnexpectedStatus(response.status, response.body))
        }
      }
      .recover { case NonFatal(e) =>
        logger.error("[IFormSubmissionConnector][submit] no response from iForms", e)
        Left(IFormSubmissionError.NoResponse(e))
      }
  }
}
