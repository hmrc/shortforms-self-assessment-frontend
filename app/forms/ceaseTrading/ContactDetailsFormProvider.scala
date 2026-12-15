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
import models.ContactDetails
import play.api.data.Form
import play.api.data.Forms.*

import javax.inject.Inject

class ContactDetailsFormProvider @Inject() extends Mappings {

  private val emailMaxLength       = 129
  private val phoneNumberMaxLength = 40
  private val regexPhoneNumber     = "^[0-9-()+ ]{0,40}$"

  def apply(): Form[ContactDetails] = Form(
    mapping(
      "emailAddress" -> text("ceaseTrading.contactDetails.error.emailAddress.required")
        .verifying(
          firstError(
            maxLength(emailMaxLength, "ceaseTrading.contactDetails.error.emailAddress.length"),
            validateEmail("ceaseTrading.contactDetails.error.emailAddress.invalid")
          )
        ),
      "phoneNumber"  -> text("ceaseTrading.contactDetails.error.phoneNumber.required")
        .verifying(
          firstError(
            maxLength(phoneNumberMaxLength, "ceaseTrading.contactDetails.error.phoneNumber.length"),
            regexp(regexPhoneNumber, "ceaseTrading.contactDetails.error.phoneNumber.invalid")
          )
        )
    )(ContactDetails.apply)(x => Some((x.emailAddress, x.phoneNumber)))
  )
}
