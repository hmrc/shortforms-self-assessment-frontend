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

import base.SpecBase
import connectors.IFormSubmissionConnector
import models.sa1.{SA1Address, SA1Reasons, SA1Submission}
import models.{IFormAcknowledgement, IFormSubmissionError}
import org.mockito.ArgumentMatchers.{any, anyString, eq as eqTo}
import org.mockito.Mockito.{never, verify, when}
import org.scalatestplus.mockito.MockitoSugar
import services.IFormsPayloadBuilder
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.http.{HeaderCarrier, SessionId}

import java.time.{Instant, LocalDate}
import scala.concurrent.Future
import scala.util.{Failure, Success}

class SA1SubmissionServiceSpec extends SpecBase with MockitoSugar {

  private val sessionHeaders  = HeaderCarrier(sessionId = Some(SessionId("session-123")))
  private val acknowledgement = IFormAcknowledgement("ack-ref-1", Instant.parse("2026-12-03T10:00:00Z"))

  private val submission = SA1Submission(
    firstName = "Sherlock",
    lastName = "Holmes",
    previousLastName = None,
    niNumber = Some("AA 12 34 56 B"),
    niNoReason = None,
    dob = LocalDate.of(1854, 1, 1),
    address = SA1Address(
      line1 = "221B Baker Street",
      line2 = "",
      town = Some("London"),
      postcode = "NW1 6XE",
      country = None
    ),
    moveToAddressOn = LocalDate.of(1887, 1, 1),
    phone = "07 123 456 789",
    email = "sherlock.holmes@consultingdetective.com",
    reasons = SA1Reasons(),
    dateLastNameChanged = None,
    personCompletingForm = Some("Sherlock Holmes")
  )

  private val fakeIFormsPayload = "<Envelope>Fake Payload</Envelope>"

  private class Setup {
    val builder: IFormsPayloadBuilder                 = mock
    val iFormSubmissionConn: IFormSubmissionConnector = mock
    val service: SA1SubmissionService                 = new SA1SubmissionService(builder, iFormSubmissionConn)
  }

  "SA1SubmissionService" - {

    "must submit the generated XML with the supplied credentials and session, returning the acknowledgement" in new Setup {
      when(builder.build(any, any, any, any, any)) thenReturn Success(fakeIFormsPayload)
      when(iFormSubmissionConn.submit(anyString())).thenReturn(Future.successful(Right(acknowledgement)))

      service
        .submit(submission, "provider-123", AffinityGroup.Individual)(sessionHeaders)
        .futureValue mustBe Right(acknowledgement)

      verify(builder)
        .build(eqTo("SA1"), eqTo("session-123"), eqTo("provider-123"), eqTo(AffinityGroup.Individual), any)
      verify(iFormSubmissionConn).submit(fakeIFormsPayload)
    }

    "must send the Agent user type when the affinity group is Agent" in new Setup {
      when(builder.build(any, any, any, any, any)) thenReturn Success(fakeIFormsPayload)
      when(iFormSubmissionConn.submit(anyString())).thenReturn(Future.successful(Right(acknowledgement)))

      service.submit(submission, "agent-456", AffinityGroup.Agent)(sessionHeaders).futureValue mustBe Right(
        acknowledgement
      )

      verify(builder)
        .build(eqTo("SA1"), eqTo("session-123"), eqTo("agent-456"), eqTo(AffinityGroup.Agent), any)
      verify(iFormSubmissionConn).submit(fakeIFormsPayload)
    }

    "must pass through any exception thrown by the payload builder" in new Setup {
      when(builder.build(any, any, any, any, any)) thenReturn Failure(
        new RuntimeException("Payload did not match schema")
      )

      private val result = service.submit(submission, "provider-123", AffinityGroup.Individual)(sessionHeaders)

      result.failed.futureValue.getMessage mustBe "Payload did not match schema"

      verify(builder)
        .build(eqTo("SA1"), eqTo("session-123"), eqTo("provider-123"), eqTo(AffinityGroup.Individual), any)
    }

    "must return the iForms error unchanged when iForms rejects the submission" in new Setup {
      val error = IFormSubmissionError.UnexpectedStatus(422, "unprocessable")

      when(builder.build(any, any, any, any, any)) thenReturn Success(fakeIFormsPayload)
      when(iFormSubmissionConn.submit(anyString())).thenReturn(Future.successful(Left(error)))

      service
        .submit(submission, "provider-123", AffinityGroup.Individual)(sessionHeaders)
        .futureValue mustBe Left(error)

      verify(builder)
        .build(eqTo("SA1"), eqTo("session-123"), eqTo("provider-123"), eqTo(AffinityGroup.Individual), any)
      verify(iFormSubmissionConn).submit(fakeIFormsPayload)
    }

    "must fail without building a payload or calling iForms when there is no session ID" in new Setup {
      service
        .submit(submission, "provider-123", AffinityGroup.Individual)(HeaderCarrier())
        .failed
        .futureValue mustBe a[IllegalStateException]

      verify(builder, never()).build(any, any, any, any, any)
      verify(iFormSubmissionConn, never()).submit(anyString())
    }
  }
}
