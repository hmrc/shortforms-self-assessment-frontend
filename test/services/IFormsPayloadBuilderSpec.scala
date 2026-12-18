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

package services

import base.SpecBase
import models.errors.IFormsSubmissionException.PayloadValidationException
import org.scalatest.LoneElement
import org.scalatest.prop.TableDrivenPropertyChecks
import org.scalatestplus.mockito.MockitoSugar
import org.xml.sax.InputSource
import uk.gov.hmrc.auth.core.AffinityGroup
import uk.gov.hmrc.auth.core.AffinityGroup.{Agent, Individual, Organisation}

import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import scala.xml.{Node, XML}

class IFormsPayloadBuilderSpec extends SpecBase with MockitoSugar with LoneElement with TableDrivenPropertyChecks {
  import org.mockito.ArgumentMatchers.any
  import org.mockito.Mockito.when

  private val mockValidator = mock[IFormsXmlValidator]
  when(mockValidator.validate(any)) thenReturn util.Success(())

  private val builderUnderTest = new IFormsPayloadBuilder(testClock, mockValidator)
  private val realValidator    = new IFormsXmlValidator
  private val realBuilder      = new IFormsPayloadBuilder(testClock, realValidator)

  private val userTypes = Table(
    "Given Affinity Group" -> "Expected User Type",
    Individual             -> "Other",
    Organisation           -> "Other",
    Agent                  -> "Agent"
  )

  "builder must" - {

    "validate the complete envelope and produce XML that also validates after serialization" in {
      val xml      = realBuilder.build("SA1", "session-abc", "12", Individual, Seq("name3" -> "Holmes")).success.value
      val factory  = DocumentBuilderFactory.newInstance()
      factory.setNamespaceAware(true)
      val document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)))

      realValidator.validate(document).isSuccess mustBe true
    }

    "accept credential IDs within the schema length limits" in {
      for (credentialId <- Seq("1", "123", "ab", "a" * 38))
        realBuilder
          .build("SA1", "session-abc", credentialId, Individual, Seq("name3" -> "Holmes"))
          .isSuccess mustBe true
    }

    "reject credential IDs outside the schema length limits" in {
      for (credentialId <- Seq("", "a" * 39))
        realBuilder
          .build("SA1", "session-abc", credentialId, Individual, Seq("name3" -> "Holmes"))
          .failure
          .exception mustBe a[PayloadValidationException]
    }

    "reject an invalid short-form body inside the envelope" in {
      realBuilder
        .build("SA1", "session-abc", "12", Individual, Seq.empty)
        .failure
        .exception mustBe a[PayloadValidationException]
    }

    "must return an Envelope containing the submitter and session details" in {
      val xml = XML.loadString(
        builderUnderTest
          .build("SA1", "session-abc", "cred-123", AffinityGroup.Individual, Seq("name3" -> "Holmes"))
          .success
          .value
      )

      xml.findElem("CredentialID").text mustBe "cred-123"
      xml.findElem("UserType").text mustBe "Other"
      xml.findElem("ID").text mustBe "9998"
      xml.findElem("Session_ID").text mustBe "session-abc"
      xml.findElem("Submitted_Date").text mustBe "1970-01-01T00:00:00.000Z"
      xml.findElem("ShortForm").getAttr("ShortForm_ID") mustBe "SA1"

      val nameElem = xml.findElem("DataItem")
      nameElem.getAttr("Name") mustBe "name3"
      nameElem.text mustBe "Holmes"
    }

    "must format DateCreated and Submitted_Date in UTC with milliseconds and a Z suffix" in {
      val xml = XML.loadString(
        builderUnderTest.build("SA1", "session-abc", "cred-123", AffinityGroup.Individual, Seq.empty).success.value
      )

      xml.findElem("DateCreated").text mustBe "1970-01-01T00:00:00.000Z"
      xml.findElem("Submitted_Date").text mustBe "1970-01-01T00:00:00.000Z"
    }

    "must map the Agent affinity group to Agent and everything else to Other" in forAll(userTypes) {
      (givenAffinityGroup, expectedUserType) =>
        val xml = XML.loadString(
          builderUnderTest.build("SA1", "session-abc", "cred-123", givenAffinityGroup, Seq.empty).success.value
        )

        xml.findElem("UserType").text mustBe expectedUserType
    }
  }

  extension (node: Node) {
    inline def findElem(tag: String): Node = (node \\ tag).toList.loneElement

    inline def getAttr(name: String): String = node.attribute(name).value.loneElement.text
  }
}
