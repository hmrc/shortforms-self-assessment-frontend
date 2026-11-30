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

package models.cwf1

import base.SpecBase
import org.scalatest.freespec.AnyFreeSpec
import play.api.libs.json.{JsError, JsString, Json}

class BusinessActivitiesSpec extends SpecBase {

  "BusinessActivities" - {

    "must deserialize valid values" in {
      BusinessActivities.values.foreach { value =>
        JsString(value.toString).validate[BusinessActivities].asOpt.value mustEqual value
      }
    }

    "must fail to deserialize invalid values" in {
      JsString("invalid value").validate[BusinessActivities] mustEqual JsError("error.invalid")
    }

    "must serialise" in {
      BusinessActivities.values.foreach { value =>
        Json.toJson(value) mustEqual JsString(value.toString)
      }
    }

    "must round-trip a set of values through JSON" in {
      val reasons: Set[BusinessActivities] = Set(BusinessActivities.Director, BusinessActivities.Examiner)

      Json.toJson(reasons).as[Set[BusinessActivities]] mustEqual reasons
    }

    "must list the options in the order they are displayed" in {
      BusinessActivities.values mustEqual Seq(
        BusinessActivities.Subcontractor,
        BusinessActivities.Fisherman,
        BusinessActivities.LandAndProperty,
        BusinessActivities.LloydsUnderwriter,
        BusinessActivities.Director,
        BusinessActivities.Examiner,
        BusinessActivities.MinisterOfReligion,
        BusinessActivities.WorkInInvestment,
        BusinessActivities.Other
      )
    }
  }
}
