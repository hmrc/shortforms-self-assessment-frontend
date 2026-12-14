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

import models.ceaseTrading.WhyStopSelfEmployment
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec

class WhyStopSelfEmploymentFormProviderSpec extends AnyWordSpec with Matchers {

  private val formProvider     = new WhyStopSelfEmploymentFormProvider()
  private val requiredErrorKey = "ceaseTrading.whyStopSelfEmployment.error.required"

  private val form = formProvider[WhyStopSelfEmployment]()

  "WhyStopSelfEmploymentFormProvider" should {

    "successfully bind a valid NoLongerSelfEmployed value" in {
      val result = form.bind(Map("value" -> WhyStopSelfEmployment.NoLongerSelfEmployed.toString))

      result.value mustBe Some(WhyStopSelfEmployment.NoLongerSelfEmployed)
    }

    "successfully bind a valid NeverBeenSelfEmployed value" in {
      val result = form.bind(Map("value" -> WhyStopSelfEmployment.NeverBeenSelfEmployed.toString))

      result.value mustBe Some(WhyStopSelfEmployment.NeverBeenSelfEmployed)
    }

    "return an error when the value is missing" in {
      val result = form.bind(Map.empty[String, String])

      result.hasErrors mustBe true
      result.errors.head.message mustBe requiredErrorKey
    }

    "return an error when the value is invalid" in {
      val result = form.bind(Map("value" -> "InvalidValue"))

      result.hasErrors mustBe true
    }
  }
}
