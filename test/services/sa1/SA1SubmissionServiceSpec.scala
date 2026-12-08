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
import models.{IFormAcknowledgement, IFormSubmissionError}
import models.sa1.{SA1Address, SA1Reasons, SA1Submission}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.{mock, never, verify, when}
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.http.{HeaderCarrier, SessionId}

import java.time.{Instant, LocalDate}
import scala.concurrent.Future

class SA1SubmissionServiceSpec extends SpecBase {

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

  private class Setup {
    protected val iFormSubmissionConn: IFormSubmissionConnector = mock(classOf[IFormSubmissionConnector])
    protected val service: SA1SubmissionService                 = new SA1SubmissionService(iFormSubmissionConn)
  }

  "SA1SubmissionService" - {

    "must submit the generated XML with the supplied credentials and session, returning the acknowledgement" in new Setup {
      when(iFormSubmissionConn.submit(anyString())).thenReturn(Future.successful(Right(acknowledgement)))

      service
        .submit(submission, "provider-123", AffinityGroup.Individual)(sessionHeaders)
        .futureValue mustBe Right(acknowledgement)

      val xml = ArgumentCaptor.forClass(classOf[String])
      verify(iFormSubmissionConn).submit(xml.capture())
      xml.getValue must include("<CredentialID>provider-123</CredentialID>")
      xml.getValue must include("session-123")
      xml.getValue must include("<UserType>Other</UserType>")
    }

    "must send the Agent user type when the affinity group is Agent" in new Setup {
      when(iFormSubmissionConn.submit(anyString())).thenReturn(Future.successful(Right(acknowledgement)))

      service.submit(submission, "agent-456", AffinityGroup.Agent)(sessionHeaders).futureValue mustBe Right(
        acknowledgement
      )

      val xml = ArgumentCaptor.forClass(classOf[String])
      verify(iFormSubmissionConn).submit(xml.capture())
      xml.getValue must include("<UserType>Agent</UserType>")
    }

    "must return the iForms error unchanged when iForms rejects the submission" in new Setup {
      val error = IFormSubmissionError.UnexpectedStatus(422, "unprocessable")
      when(iFormSubmissionConn.submit(anyString())).thenReturn(Future.successful(Left(error)))

      service
        .submit(submission, "provider-123", AffinityGroup.Individual)(sessionHeaders)
        .futureValue mustBe Left(SA1SubmissionError.IFormsFailed(error))
    }

    "must fail without calling iForms when there is no session ID" in new Setup {
      service
        .submit(submission, "provider-123", AffinityGroup.Individual)(HeaderCarrier())
        .failed
        .futureValue mustBe a[IllegalStateException]

      verify(iFormSubmissionConn, never()).submit(anyString())
    }
  }
}
