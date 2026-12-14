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

package models.ceaseTrading

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.*

class WhyStopSelfEmploymentSpec extends AnyWordSpec with Matchers {

  "WhyStopSelfEmployment" should {

    "serialize NoLongerSelfEmployed to JSON" in {
      Json.toJson(WhyStopSelfEmployment.NoLongerSelfEmployed) mustBe
        JsString("NoLongerSelfEmployed")
    }

    "serialize NeverBeenSelfEmployed to JSON" in {
      Json.toJson(WhyStopSelfEmployment.NeverBeenSelfEmployed) mustBe
        JsString("NeverBeenSelfEmployed")
    }

    "deserialize NoLongerSelfEmployed from JSON" in {
      JsString("NoLongerSelfEmployed").as[WhyStopSelfEmployment] mustBe
        WhyStopSelfEmployment.NoLongerSelfEmployed
    }

    "deserialize NeverBeenSelfEmployed from JSON" in {
      JsString("NeverBeenSelfEmployed").as[WhyStopSelfEmployment] mustBe
        WhyStopSelfEmployment.NeverBeenSelfEmployed
    }

    "return an error for an invalid JSON string" in {
      JsString("InvalidValue").validate[WhyStopSelfEmployment].isError mustBe true
    }

    "return an error for a non-string JSON value" in {
      JsNumber(123).validate[WhyStopSelfEmployment].isError mustBe true
    }
  }
}
