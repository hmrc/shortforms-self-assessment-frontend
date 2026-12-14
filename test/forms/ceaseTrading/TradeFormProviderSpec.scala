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

class TradeFormProviderSpec extends StringFieldBehaviours {

  val requiredKey = "ceaseTrading.trade.error.required"
  val lengthKey   = "ceaseTrading.trade.error.length"
  val maxLength   = 100

  val form = new TradeFormProvider()()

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
        "Selling goods",
        "Providing services",
        "Retail trade",
        "Online business",
        "Wholesale and distribution"
      )

      validData.foreach { data =>
        val result = form.bind(Map(fieldName -> data))
        result.errors mustBe empty
      }
    }
  }
}
