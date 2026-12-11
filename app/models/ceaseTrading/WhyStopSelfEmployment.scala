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

import models.Enumerable
import play.api.libs.json.{Format, JsError, JsString, JsSuccess, Reads, Writes}

import scala.util.Try

enum WhyStopSelfEmployment {
  case NoLongerSelfEmployed, NeverBeenSelfEmployed
}

object WhyStopSelfEmployment {

  given Enumerable[WhyStopSelfEmployment] =
    Enumerable(values.map(value => value.toString -> value)*)

  given Format[WhyStopSelfEmployment] = Format(
    Reads {
      case JsString(value) =>
        Try(WhyStopSelfEmployment.valueOf(value))
          .map(JsSuccess(_))
          .getOrElse(JsError(s"Invalid WhyStopSelfEmployment type: $value"))

      case _ =>
        JsError("WhyStopSelfEmployment must be a string")
    },
    Writes(value => JsString(value.toString))
  )
}
