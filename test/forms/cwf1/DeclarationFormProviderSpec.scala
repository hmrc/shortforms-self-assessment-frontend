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

class DeclarationFormProviderSpec extends StringFieldBehaviours {

  val form = new DeclarationFormProvider()()

  ".fullName" - {

    val fieldName   = "fullName"
    val requiredKey = "cwf1.declaration.error.fullName.required"
    val invalidKey  = "cwf1.declaration.error.fullName.invalid"
    val lengthKey   = "cwf1.declaration.error.fullName.length"
    val maxLength   = 100

    "must bind successfully for a valid fullName format" in {
      val validName = "scott"

      val result = form.bind(Map(fieldName -> validName, "capacity" -> "agent"))
      result.errors mustBe empty
    }

    "must fail to bind when fullName is invalid" in {
      val invalidName = "name-*&5%"

      val result = form.bind(Map(fieldName -> invalidName, "capacity" -> "agent"))
      result.errors mustBe List(
        FormError(fieldName, invalidKey, Seq("^[A-Za-z0-9-' ]{1,100}$"))
      )
    }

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
  }

  ".capacity" - {

    val fieldName   = "capacity"
    val requiredKey = "cwf1.declaration.error.capacity.required"
    val lengthKey   = "cwf1.declaration.error.capacity.length"
    val maxLength   = 20

    "must bind successfully for a valid capacity format" in {
      val capacity = "agent"

      val result = form.bind(Map("fullName" -> "scott", fieldName -> capacity))
      result.errors mustBe empty
    }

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
  }
}
