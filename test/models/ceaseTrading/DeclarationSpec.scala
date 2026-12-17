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

import base.SpecBase
import play.api.libs.json.Json

class DeclarationSpec extends SpecBase {

  "Declaration" - {
    val declaration: Declaration = Declaration(fullName = "Arman", capacity = "MMA Fighter")

    "must round-trip through JSON" in {
      Json.toJson(declaration).as[Declaration] mustEqual declaration
    }

    "must serialise with fullName and capacity keys" in {
      Json.toJson(declaration) mustEqual
        Json.obj("fullName" -> "Arman", "capacity" -> "MMA Fighter")
    }
  }
}
