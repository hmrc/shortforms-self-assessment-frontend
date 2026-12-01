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

import forms.behaviours.CheckboxFieldBehaviours
import models.cwf1.BusinessActivities
import play.api.data.FormError

class BusinessActivitiesFormProviderSpec extends CheckboxFieldBehaviours {

  val form = new BusinessActivitiesFormProvider()()

  ".value" - {

    val fieldName        = "value"
    val requiredKey      = "cwf1.businessActivities.error.required"
    val invalidSelection = "cwf1.businessActivities.error.invalidSelection"

    behave like checkboxField[BusinessActivities](
      form,
      fieldName,
      validValues = BusinessActivities.values,
      invalidError = FormError(s"$fieldName[0]", "error.invalid")
    )

    behave like mandatoryCheckboxField(
      form,
      fieldName,
      requiredKey
    )

    "bind multiple selected values" in {
      val data = Map(
        s"$fieldName[0]" -> BusinessActivities.Director.toString,
        s"$fieldName[1]" -> BusinessActivities.Examiner.toString
      )

      val result = form.bind(data)

      result.get mustEqual Set(BusinessActivities.Director, BusinessActivities.Examiner)
      result.errors mustBe empty
    }

    "must return error while empty selection of values" in {

      val data = Map.empty[String, String]

      val result = form.bind(data)

      result.errors mustEqual Seq(FormError("value", requiredKey))

    }

    "must return success with binding single Other checkbox value" in {
      val data = Map(
        s"$fieldName[0]" -> BusinessActivities.Other.toString
      )

      val result = form.bind(data)

      result.get mustEqual Set(BusinessActivities.Other)
      result.errors mustBe empty
    }

    "must return error message when multi selection values along with Other checkbox" in {
      val data = Map(
        s"$fieldName[0]" -> BusinessActivities.Director.toString,
        s"$fieldName[1]" -> BusinessActivities.Other.toString
      )

      val result = form.bind(data)

      result.errors mustEqual Seq(FormError("value", invalidSelection))
    }

  }
}
