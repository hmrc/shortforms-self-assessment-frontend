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
import play.api.data.FormError

class PersonOrFirmNameFormProviderSpec extends StringFieldBehaviours {

  val requiredKey = "cwf1.personOrFirmName.error.required"
  val lengthKey   = "cwf1.personOrFirmName.error.length"
  val invalidKey  = "cwf1.personOrFirmName.error.invalid"
  val maxLength   = 100
  val nameRegex   = "^[A-Za-z0-9-' ]{1,100}$"

  val form = new PersonOrFirmNameFormProvider()()

  ".value" - {

    val fieldName = "value"

    behave like fieldWithMaxLength(
      form,
      fieldName,
      maxLength = maxLength,
      lengthError = FormError(fieldName, lengthKey, Seq(maxLength))
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )

    "must bind valid data" in {

      val validData = List(
        "Acme Ltd",
        "O'Connor Builders",
        "Smith-Jones Plumbing",
        "Unit 4 Services 2024",
        "A" * maxLength
      )

      validData.foreach { data =>
        val result = form.bind(Map(fieldName -> data))
        result.errors mustBe empty
        result.value mustBe Some(data)
      }
    }

    "must not bind data with invalid characters" in {

      val invalidData = List(
        "Acme & Sons",
        "Acme Ltd.",
        "Acme, Ltd",
        "Acme_Ltd",
        "Acme@Ltd",
        "Acme (UK)",
        "Café Rouge"
      )

      invalidData.foreach { data =>
        val result = form.bind(Map(fieldName -> data))
        result.errors mustBe Seq(FormError(fieldName, invalidKey, Seq(nameRegex)))
      }
    }

    "must only report the length error when the value is too long and has invalid characters" in {
      val result = form.bind(Map(fieldName -> ("&" * (maxLength + 1))))

      result.errors mustBe Seq(FormError(fieldName, lengthKey, Seq(maxLength)))
    }
  }
}
