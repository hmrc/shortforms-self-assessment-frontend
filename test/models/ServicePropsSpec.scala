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
import play.api.mvc.AnyContentAsEmpty
import play.api.test.FakeRequest

class ServicePropsSpec extends SpecBase {

  "get" - {

    "return the default service properties when the journey is not recognised" in {
      implicit val request: FakeRequest[AnyContentAsEmpty.type] = FakeRequest("GET", "/unknown")

      ServiceProps.get mustBe ServiceProps(
        "service.name",
        "https://www.gov.uk",
        "https://www.gov.uk"
      )
    }

    "return the correct service properties for SA1" in {
      implicit val request: FakeRequest[AnyContentAsEmpty.type] =
        FakeRequest("GET", "/self-assessment-forms/sa1/start")

      ServiceProps.get mustBe ServiceProps(
        "service.sa1.name",
        "/self-assessment-forms/sa1/start",
        "/self-assessment-forms/sa1/leave-form"
      )
    }

    "return the correct service properties for CWF1" in {
      implicit val request: FakeRequest[AnyContentAsEmpty.type] =
        FakeRequest("GET", "/self-assessment-forms/cwf1/start")

      ServiceProps.get mustBe ServiceProps(
        "service.cwf1.name",
        "/self-assessment-forms/cwf1/start",
        "/self-assessment-forms/cwf1/leave-form"
      )
    }

    "return the correct service properties for Cease Trading" in {
      implicit val request: FakeRequest[AnyContentAsEmpty.type] =
        FakeRequest("GET", "/self-assessment-forms/ceasetrading/start")

      ServiceProps.get mustBe ServiceProps(
        "service.ceasetrading.name",
        "/self-assessment-forms/ceasetrading/start",
        "/self-assessment-forms/ceasetrading/leave-form"
      )
    }
  }
}
