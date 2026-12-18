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

package forms.ceaseTrading

import forms.behaviours.StringFieldBehaviours
import play.api.data.FormError

class DeclarationFormProviderSpec extends StringFieldBehaviours {

  val form            = new DeclarationFormProvider()()
  val validationRegex = "^(.){1,50}$"

  ".fullName" - {

    val fieldName   = "fullName"
    val requiredKey = "ceaseTrading.declaration.error.fullName.required"
    val invalidKey  = "ceaseTrading.declaration.error.fullName.invalid"
    val maxLength   = 50

    Seq(
      "a typical name"                      -> "Jane Smith",
      "a name with punctuation and accents" -> "Zoë O'Connor-Smith",
      "a single character"                  -> "J",
      "a name at the maximum length"        -> "a" * maxLength
    ).foreach { case (description, validValue) =>
      s"must bind $description" in {
        val result = form.bind(Map(fieldName -> validValue)).apply(fieldName)

        result.value mustBe Some(validValue)
        result.errors mustBe empty
      }
    }

    behave like fieldWithMaxLength(
      form,
      fieldName,
      maxLength = maxLength,
      lengthError = FormError(fieldName, invalidKey, Seq(validationRegex))
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )
  }

  ".capacity" - {

    val fieldName   = "capacity"
    val requiredKey = "ceaseTrading.declaration.error.capacity.required"
    val invalidKey  = "ceaseTrading.declaration.error.capacity.invalid"
    val maxLength   = 50

    Seq(
      "a typical capacity"               -> "Director",
      "a capacity with punctuation"      -> "Partner / Company Secretary",
      "a single character"               -> "D",
      "a capacity at the maximum length" -> "a" * maxLength
    ).foreach { case (description, validValue) =>
      s"must bind $description" in {
        val result = form.bind(Map(fieldName -> validValue)).apply(fieldName)

        result.value mustBe Some(validValue)
        result.errors mustBe empty
      }
    }

    behave like fieldWithMaxLength(
      form,
      fieldName,
      maxLength = maxLength,
      lengthError = FormError(fieldName, invalidKey, Seq(validationRegex))
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )
  }
}
