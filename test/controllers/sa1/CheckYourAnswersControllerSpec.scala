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

package controllers.sa1

import base.SpecBase
import controllers.MockAppControllerComponents
import models.address.{AddressDetails, ConfirmedAddress, Country}
import models.sa1.{Name, PreviousName, WhyTaxReturn}
import models.ContactDetails
import models.{CheckMode, UserAnswers}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.{mock, verify, when}
import pages.AddressPage
import pages.sa1.{AddPreviousLastNamePage, ContactDetailsPage, DateOfBirthPage, DoYouHaveANinoPage, EnterNationalInsuranceNumberPage, MoveAddressPage, NamePage, PreviousLastNamePage, WhyTaxReturnPage}
import play.api.i18n.Messages
import play.api.mvc.Request
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.{HtmlContent, Text}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import views.html.sa1.CheckYourAnswersView

import java.time.LocalDate

class CheckYourAnswersControllerSpec extends SpecBase {

  "SA1 Check Your Answers Controller" - {

    "must return OK and render the view when all answers are present" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, true)
        .success
        .value
        .set(PreviousLastNamePage, PreviousName("Previous Name", LocalDate.now()))
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, true)
        .success
        .value
        .set(EnterNationalInsuranceNumberPage, "AB123456C")
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe OK
      contentAsString(result) mustBe stubContent

      private val (personalDetails, applicationDetails) = capturedSummaries()

      val personalDetailsRows: Seq[SummaryListRow]    = personalDetails.rows
      val applicationDetailsRows: Seq[SummaryListRow] = applicationDetails.rows

      personalDetailsRows    must have size 12
      applicationDetailsRows must have size 6

      personalDetailsRows.map(_.key.content.asInstanceOf[Text].value) must contain allOf (
        msgs("sa1.name.firstName.checkYourAnswersLabel"),
        msgs("sa1.name.lastName.checkYourAnswersLabel"),
        msgs("sa1.addPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.date.checkYourAnswersLabel"),
        msgs("sa1.dateOfBirth.checkYourAnswersLabel"),
        msgs("sa1.address.checkYourAnswersLabel"),
        msgs("sa1.moveAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.emailAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.phoneNumber.checkYourAnswersLabel"),
        msgs("sa1.doYouHaveANino.checkYourAnswersLabel"),
        msgs("sa1.enterNationalInsuranceNumber.checkYourAnswersLabel")
      )

      applicationDetailsRows.map(_.key.content.asInstanceOf[Text].value) must contain allOf (
        msgs("sa1.whyTaxReturn.reason.checkYourAnswersLabel"),
        msgs("sa1.whyTaxReturn.startDate.checkYourAnswersLabel")
      )

    }

    "must render to the first page (Name page) when nothing has been answered" in new Setup {
      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.NameController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to the first missing details' input page when more than one data are missing (dob and contact details missing)" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.DateOfBirthController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to NameController when NamePage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.NameController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to AddPreviousLastNameController when AddPreviousLastNamePage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.AddPreviousLastNameController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to DateOfBirthController when DateOfBirthPage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.DateOfBirthController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to AddressLookupController when AddressPage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(controllers.sa1.routes.AddressLookupController.change(userAnswersId).url)
    }

    "must redirect to MoveAddressController when MoveAddressPage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.MoveAddressController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to ContactDetailsController when ContactDetailsPage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.ContactDetailsController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to DoYouHaveANinoController when DoYouHaveANinoPage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.DoYouHaveANinoController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must redirect to WhyTaxReturnController when WhyTaxReturnPage is missing" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, false)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER
      redirectLocation(result) mustBe Some(
        controllers.sa1.routes.WhyTaxReturnController.onPageLoad(userAnswersId, CheckMode).url
      )
    }

    "must render when AddPreviousLastName is Yes but details have not been entered" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, true)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, true)
        .success
        .value
        .set(EnterNationalInsuranceNumberPage, "AB123456C")
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe OK
      contentAsString(result) mustBe stubContent

      private val (personalDetails, applicationDetails) = capturedSummaries()

      val personalDetailsRows: Seq[SummaryListRow]    = personalDetails.rows
      val applicationDetailsRows: Seq[SummaryListRow] = applicationDetails.rows

      personalDetailsRows    must have size 12
      applicationDetailsRows must have size 6

      personalDetailsRows.map(_.key.content.asInstanceOf[Text].value) must contain allOf (
        msgs("sa1.name.firstName.checkYourAnswersLabel"),
        msgs("sa1.name.lastName.checkYourAnswersLabel"),
        msgs("sa1.addPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.date.checkYourAnswersLabel"),
        msgs("sa1.dateOfBirth.checkYourAnswersLabel"),
        msgs("sa1.address.checkYourAnswersLabel"),
        msgs("sa1.moveAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.emailAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.phoneNumber.checkYourAnswersLabel"),
        msgs("sa1.doYouHaveANino.checkYourAnswersLabel"),
        msgs("sa1.enterNationalInsuranceNumber.checkYourAnswersLabel")
      )

      applicationDetailsRows.map(_.key.content.asInstanceOf[Text].value) must contain allOf (
        msgs("sa1.whyTaxReturn.reason.checkYourAnswersLabel"),
        msgs("sa1.whyTaxReturn.startDate.checkYourAnswersLabel")
      )
    }

    "must render when DoYouHaveANinoPage is Yes but no NINO has been entered" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, true)
        .success
        .value
        .set(PreviousLastNamePage, PreviousName("Previous Name", LocalDate.now()))
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, true)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe OK
      contentAsString(result) mustBe stubContent

      private val (personalDetails, applicationDetails) = capturedSummaries()

      val personalDetailsRows: Seq[SummaryListRow]    = personalDetails.rows
      val applicationDetailsRows: Seq[SummaryListRow] = applicationDetails.rows

      personalDetailsRows    must have size 12
      applicationDetailsRows must have size 6

      personalDetailsRows.map(_.key.content.asInstanceOf[Text].value) must contain allOf (
        msgs("sa1.name.firstName.checkYourAnswersLabel"),
        msgs("sa1.name.lastName.checkYourAnswersLabel"),
        msgs("sa1.addPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.date.checkYourAnswersLabel"),
        msgs("sa1.dateOfBirth.checkYourAnswersLabel"),
        msgs("sa1.address.checkYourAnswersLabel"),
        msgs("sa1.moveAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.emailAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.phoneNumber.checkYourAnswersLabel"),
        msgs("sa1.doYouHaveANino.checkYourAnswersLabel"),
        msgs("sa1.enterNationalInsuranceNumber.checkYourAnswersLabel")
      )
    }

    "must render when DoYouHaveANinoPage is No but reason has not been entered" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, true)
        .success
        .value
        .set(PreviousLastNamePage, PreviousName("Previous Name", LocalDate.now()))
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, false)
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe OK
      contentAsString(result) mustBe stubContent

      private val (personalDetails, applicationDetails) = capturedSummaries()

      val personalDetailsRows: Seq[SummaryListRow]    = personalDetails.rows
      val applicationDetailsRows: Seq[SummaryListRow] = applicationDetails.rows

      personalDetailsRows    must have size 12
      applicationDetailsRows must have size 6

      personalDetailsRows.map(_.key.content.asInstanceOf[Text].value) must contain allOf (
        msgs("sa1.name.firstName.checkYourAnswersLabel"),
        msgs("sa1.name.lastName.checkYourAnswersLabel"),
        msgs("sa1.addPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.checkYourAnswersLabel"),
        msgs("sa1.enterPreviousLastName.date.checkYourAnswersLabel"),
        msgs("sa1.dateOfBirth.checkYourAnswersLabel"),
        msgs("sa1.address.checkYourAnswersLabel"),
        msgs("sa1.moveAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.emailAddress.checkYourAnswersLabel"),
        msgs("sa1.contactDetails.phoneNumber.checkYourAnswersLabel"),
        msgs("sa1.doYouHaveANino.checkYourAnswersLabel"),
        msgs("sa1.noNinoReason.checkYourAnswersLabel")
      )
    }

    "must include the escaped full address with its ALF change link" in new Setup {
      override def userAnswers: UserAnswers = emptyUserAnswers
        .set(NamePage, Name("Name", "Surname"))
        .success
        .value
        .set(AddPreviousLastNamePage, true)
        .success
        .value
        .set(PreviousLastNamePage, PreviousName("Previous Name", LocalDate.now()))
        .success
        .value
        .set(AddressPage, confirmedAddress)
        .success
        .value
        .set(DateOfBirthPage, LocalDate.now())
        .success
        .value
        .set(MoveAddressPage, LocalDate.now())
        .success
        .value
        .set(ContactDetailsPage, ContactDetails("test@example.com", "07878787878"))
        .success
        .value
        .set(DoYouHaveANinoPage, true)
        .success
        .value
        .set(EnterNationalInsuranceNumberPage, "AB123456C")
        .success
        .value
        .set(WhyTaxReturnPage, Set(WhyTaxReturn.Other, WhyTaxReturn.CompanyDirector, WhyTaxReturn.CapitalGainsTax))
        .success
        .value

      private val result = controller.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustBe OK

      private val (personalDetails, _) = capturedSummaries()
      private val rows                 = personalDetails.rows

      rows must have size 12

      private val addressRow  = rows(6)
      private val addressHtml = addressRow.value.content.asInstanceOf[HtmlContent].value.toString

      addressHtml must include("&lt;script&gt;")
      addressHtml must not include "<script>alert"
      addressHtml must include("A very long address line that is not truncated")
      addressHtml must include("Town")
      addressHtml must include("AA1 1AA")
      addressHtml must include("United Kingdom")
      addressHtml must not include "998877665544"

      addressRow.actions.value.items.map(_.href) mustBe
        Seq(routes.AddressLookupController.change(userAnswersId).url)
    }

    "must redirect to declaration page when submitted" in new Setup {
      private val result = controller.onSubmit(userAnswersId)(FakeRequest())

      status(result) mustBe SEE_OTHER

      redirectLocation(result) mustBe
        Some(routes.DeclarationController.onPageLoad(userAnswersId).url)
    }
  }

  trait Setup {
    def userAnswers: UserAnswers           = emptyUserAnswers
    protected val msgs                     = stubMessages()
    val confirmedAddress: ConfirmedAddress = ConfirmedAddress(
      AddressDetails(
        Seq("<script>alert('address')</script>", "A very long address line that is not truncated"),
        town = Some("Town"),
        postcode = Some("AA1 1AA"),
        country = Some(Country("GB", "United Kingdom"))
      ),
      auditRef = "audit-ref",
      uprn = Some(998877665544L)
    )

    val stubContent: String            = "Check your answers view"
    val stubView: CheckYourAnswersView = mock(classOf[CheckYourAnswersView])

    when(
      stubView.apply(
        any[String],
        any[SummaryList],
        any[SummaryList]
      )(any[Request[?]], any[Messages])
    ).thenReturn(Html(stubContent))

    val controller = new CheckYourAnswersController(
      new MockAppControllerComponents(userAnswers),
      stubView
    )

    def capturedSummaries(): (SummaryList, SummaryList) = {
      val personalDetailsCaptor = ArgumentCaptor.forClass(classOf[SummaryList])

      val applicationDetailsCaptor = ArgumentCaptor.forClass(classOf[SummaryList])

      verify(stubView).apply(
        any[String],
        personalDetailsCaptor.capture(),
        applicationDetailsCaptor.capture()
      )(any[Request[?]], any[Messages])

      (
        personalDetailsCaptor.getValue,
        applicationDetailsCaptor.getValue
      )
    }
  }
}
