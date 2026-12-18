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

package models

import base.SpecBase
import play.api.libs.json.*

class JourneyTypeSpec extends SpecBase {

  "JourneyType" - {

    "Reads" - {

      "read SA1 from JSON" in {
        Json.fromJson[JourneyType](JsString("SA1")) mustBe JsSuccess(JourneyType.SA1)
      }

      "read CeaseTrading from JSON" in {
        Json.fromJson[JourneyType](JsString("CeaseTrading")) mustBe JsSuccess(JourneyType.CeaseTrading)
      }

      "read CWF1 from JSON" in {
        Json.fromJson[JourneyType](JsString("CWF1")) mustBe JsSuccess(JourneyType.CWF1)
      }

      "return JsError for an unsupported journey type" in {
        Json.fromJson[JourneyType](JsString("Unknown")) mustBe a[JsError]
      }

      "return JsError when JSON is not a string" in {
        Json.fromJson[JourneyType](JsNumber(123)) mustBe a[JsError]
      }
    }

    "Writes" - {

      "write SA1 as JSON" in {
        Json.toJson(JourneyType.SA1) mustBe JsString("SA1")
      }

      "write CeaseTrading as JSON" in {
        Json.toJson(JourneyType.CeaseTrading) mustBe JsString("CeaseTrading")
      }

      "write CWF1 as JSON" in {
        Json.toJson(JourneyType.CWF1) mustBe JsString("CWF1")
      }
    }
  }
}
