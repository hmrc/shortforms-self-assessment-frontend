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

import forms.mappings.Mappings
import models.ceaseTrading.Declaration
import play.api.data.Form
import play.api.data.Forms.*

import javax.inject.Inject

class DeclarationFormProvider @Inject() extends Mappings {

  private val regex = "^(.){1,50}$"

  def apply(): Form[Declaration] = Form(
    mapping(
      "fullName" -> text("ceaseTrading.declaration.error.fullName.required")
        .verifying(regexp(regex, "ceaseTrading.declaration.error.fullName.invalid")),
      "capacity" -> text("ceaseTrading.declaration.error.capacity.required")
        .verifying(regexp(regex, "ceaseTrading.declaration.error.capacity.invalid"))
    )(Declaration.apply)(x => Some((x.fullName, x.capacity)))
  )
}
