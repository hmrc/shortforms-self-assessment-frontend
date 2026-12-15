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

package services.cwf1

import base.SpecBase
import ch.qos.logback.classic.Level
import connectors.IFormSubmissionConnector
import models.IFormAcknowledgement
import models.JourneyType.CWF1ST
import models.cwf1.{Declaration, SampleCwf1Data}
import models.errors.IFormsSubmissionException.IncompleteAnswersException
import org.scalatest.LoneElement
import org.scalatestplus.mockito.MockitoSugar
import pages.cwf1.AreYouAnAgentPage
import play.api.Logger
import services.IFormsPayloadBuilder
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.auth.core.AffinityGroup.Individual
import uk.gov.hmrc.http.{HeaderCarrier, SessionId}
import uk.gov.hmrc.play.bootstrap.tools.LogCapturing

import scala.concurrent.Future
import scala.util.{Failure, Success}

class CWF1SubmissionServiceSpec
    extends SpecBase
    with MockitoSugar
    with SampleCwf1Data
    with LogCapturing
    with LoneElement {
  import org.mockito.ArgumentMatchers.{any, eq as eqTo}
  import org.mockito.Mockito.{verify, when}

  private val logger = Logger(classOf[CWF1SubmissionService])

  private val completeUserAnswers = emptyUserAnswers
    .copy(journeyType = CWF1ST)
    .add(samplePersonalInfo)
    .add(sampleBusinessInfo)
    .setOrFail(AreYouAnAgentPage, false)

  "service must" - {

    "fail with incomplete answers exception and log error when" - {

      "user answers are incomplete" in new Setup {
        withCaptureOfLoggingFrom(logger) { logs =>
          given HeaderCarrier = HeaderCarrier(sessionId = Some(SessionId("session-id-123")))

          val declaration = Declaration("Sherlock Holmes", "Business Owner")
          val result      = serviceUnderTest.submit(testUserId, Individual, emptyUserAnswers, declaration)

          result.failed.futureValue mustBe an[IncompleteAnswersException]

          val log = logs.loneElement
          log.getLevel mustBe Level.ERROR
          log.getMessage must startWith("Failed to submit CWF1ST to IForms")
        }
      }

      "session ID is missing from request" in new Setup {
        withCaptureOfLoggingFrom(logger) { logs =>
          given HeaderCarrier = HeaderCarrier(sessionId = None)

          val declaration = Declaration("Jane Marple", "Business Owner")
          val result      = serviceUnderTest
            .submit(testUserId, Individual, completeUserAnswers, declaration)
            .failed
            .futureValue

          result mustBe an[IllegalStateException]
          result.getMessage must include("session ID")

          val log = logs.loneElement
          log.getLevel mustBe Level.ERROR
          log.getMessage must startWith("Failed to submit CWF1ST to IForms")
        }
      }

      "XML payload building fails" in new Setup {
        withCaptureOfLoggingFrom(logger) { logs =>
          given HeaderCarrier = HeaderCarrier(sessionId = Some(SessionId("session-id-123")))

          when(builder.build(any, any, any, any, any)) thenReturn Failure(
            new RuntimeException("Document did not match schema")
          )

          val declaration = Declaration("Jane Marple", "Business Owner")
          val result      = serviceUnderTest.submit(testUserId, Individual, completeUserAnswers, declaration)

          result.failed.futureValue mustBe a[RuntimeException]
          result.failed.futureValue.getMessage mustBe "Document did not match schema"

          verify(builder)
            .build(eqTo("CWF1ST"), eqTo("session-id-123"), eqTo(completeUserAnswers.userId), eqTo(Individual), any)

          val log = logs.loneElement
          log.getLevel mustBe Level.ERROR
          log.getMessage must startWith("Failed to submit CWF1ST to IForms")
        }
      }
    }

    "yield IForms call result when" - {
      "connector succeeds" in new Setup {
        private given HeaderCarrier = HeaderCarrier(sessionId = Some(SessionId("session-id-123")))

        val fakeIFormsPayload = "<Envelope></Envelope>"
        when(builder.build(any, any, any, any, any)) thenReturn Success(fakeIFormsPayload)

        val fakeIFormsResult = IFormAcknowledgement("SomeAcknowledgmentRef", unixEpoch)
        when(connector.submit(any)) thenReturn Future.successful(Right(fakeIFormsResult))

        private val declaration = Declaration("Jane Marple", "Business Owner")
        private val result      = serviceUnderTest.submit(testUserId, Individual, completeUserAnswers, declaration)

        result.futureValue mustBe Right(fakeIFormsResult)

        verify(builder)
          .build(eqTo("CWF1ST"), eqTo("session-id-123"), eqTo(completeUserAnswers.userId), eqTo(Individual), any)
        verify(connector).submit(fakeIFormsPayload)
      }
    }
  }

  private class Setup {
    val builder: IFormsPayloadBuilder       = mock
    val connector: IFormSubmissionConnector = mock

    val serviceUnderTest = new CWF1SubmissionService(testClock, builder, connector)
  }
}
