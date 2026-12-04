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

package forms.cwf1

import forms.behaviours.StringFieldBehaviours
import org.scalatest.LoneElement
import play.api.data.FormError

class BusinessNameFormProviderSpec extends StringFieldBehaviours with LoneElement {

  private val form = new BusinessNameFormProvider()()

  private val validBusinessNames = Table(
    "Valid Business Name",
    "Mystery Inc",
    "Omnicorp",
    "a" * 100,
    "A1B2C3"
  )

  private val invalidBusinessNames = Table(
    "Invalid Business Name",
    "Hello #world",
    "Price: $50",
    "A < B",
    "File \\ path",
    "Bank of San José",
    "\"Line1\\nLine2\""
  )

  "field 'value'" - {

    val fieldName   = "value"
    val requiredKey = "businessName.error.required"
    val lengthKey   = "businessName.error.length"
    val invalidKey  = "businessName.error.invalid"

    "bind valid names" in forAll(validBusinessNames) { businessName =>
      val result = form.bind(
        Map(fieldName -> businessName)
      )

      result.errors mustBe empty
    }

    "reject names longer than 100 characters" in {
      val expectedError = FormError(fieldName, lengthKey, Seq(100))

      val longName = "A" * 101

      val result = form.bind(
        Map(fieldName -> longName)
      )

      result.errors.loneElement mustBe expectedError
    }

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )

    "must reject invalid name formats" in forAll(invalidBusinessNames) { businessName =>
      val expectedError = FormError(fieldName, invalidKey, Seq("^[A-Za-z0-9-' ]+$"))

      val result = form.bind(Map(fieldName -> businessName))

      result.errors.loneElement mustBe expectedError
    }
  }
}
