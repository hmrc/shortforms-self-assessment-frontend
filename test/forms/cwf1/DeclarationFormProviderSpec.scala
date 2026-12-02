package forms.cwf1

import forms.behaviours.StringFieldBehaviours
import forms.cwf1.DeclarationFormProvider
import play.api.data.FormError

class DeclarationFormProviderSpec extends StringFieldBehaviours {

  val form = new DeclarationFormProvider()()

  ".fullName" - {

    val fieldName = "fullName"
    val requiredKey = "declaration.error.fullName.required"
    val lengthKey = "declaration.error.fullName.length"
    val maxLength = 100

    behave like fieldThatBindsValidData(
      form,
      fieldName,
      stringsWithMaxLength(maxLength)
    )

    behave like fieldWithMaxLength(
      form,
      fieldName,
      maxLength = maxLength,
      lengthError = FormError(fieldName, lengthKey, Seq(maxLength))
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )
  }

  ".capacity" - {

    val fieldName = "capacity"
    val requiredKey = "declaration.error.capacity.required"
    val lengthKey = "declaration.error.capacity.length"
    val maxLength = 100

    behave like fieldThatBindsValidData(
      form,
      fieldName,
      stringsWithMaxLength(maxLength)
    )

    behave like fieldWithMaxLength(
      form,
      fieldName,
      maxLength = maxLength,
      lengthError = FormError(fieldName, lengthKey, Seq(maxLength))
    )

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )
  }
}
