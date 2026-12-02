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

import forms.mappings.Mappings
import models.cwf1.Declaration
import play.api.data.Form
import play.api.data.Forms.*

import javax.inject.Inject

class DeclarationFormProvider @Inject() extends Mappings {
  val fullNameRegex              = "^[A-Za-z0-9-' ]{1,100}$"
  val capacityRegex              = "^(.){1,20}$"
  def apply(): Form[Declaration] = Form(
    mapping(
      "fullName" -> text("cwf1.declaration.error.fullName.required")
        .verifying(
          firstError(
            maxLength(100, "cwf1.declaration.error.fullName.length"),
            regexp(fullNameRegex, "cwf1.declaration.error.fullName.invalid")
          )
        ),
      "capacity" -> text("cwf1.declaration.error.capacity.required")
        .verifying(
          firstError(
            maxLength(20, "cwf1.declaration.error.capacity.length"),
            regexp(capacityRegex, "cwf1.declaration.error.capacity.invalid")
          )
        )
    )(Declaration.apply)(x => Some((x.fullName, x.capacity)))
  )
}
