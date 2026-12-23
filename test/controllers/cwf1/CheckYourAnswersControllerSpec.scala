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

package controllers.cwf1

import base.{Cwf1UserAnswersFixtures, SpecBase}
import controllers.MockAppControllerComponents
import models.cwf1.{AddressType, AgentDetails}
import models.{CheckMode, JourneyType, UserAnswers}
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatest.prop.TableDrivenPropertyChecks
import org.scalatestplus.mockito.MockitoSugar
import pages.{EnterNiNumberPage, HomeAddressPage}
import pages.cwf1.*
import play.api.i18n.Messages
import play.api.mvc.{Call, Request}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import play.twirl.api.Html
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.{HtmlContent, Text}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import views.html.cwf1.CheckYourAnswersView

import java.time.LocalDate
import scala.jdk.CollectionConverters.*

class CheckYourAnswersControllerSpec extends SpecBase with MockitoSugar with TableDrivenPropertyChecks {

  private val completeAnswers = Cwf1UserAnswersFixtures.completeAnswers(userAnswersId, testUserId)

  "CheckYourAnswers Controller" - {

    "must return OK and the correct view for a GET when every answer has been given" in new Setup(completeAnswers) {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual OK
      contentAsString(result) mustEqual stubContent
      displayedRows().flatMap(enterInformationLink) mustBe empty
    }

    "must redirect to the first missing detail for a GET when the journey has not been finished" in new Setup(
      UserAnswers(userAnswersId, testUserId, JourneyType.CWF1ST)
        .update(AreYouAnAgentPage, false)
        .update(SelfEmployedWorkPage, "Graphic designer")
    ) {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual routes.EnterNiNumberController.onPageLoad(userAnswersId, CheckMode).url
    }

    "must redirect to NI number when agent details and NI number are missing" in new Setup(
      UserAnswers(userAnswersId, testUserId, JourneyType.CWF1ST)
        .update(AreYouAnAgentPage, true)
    ) {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual routes.EnterNiNumberController.onPageLoad(userAnswersId, CheckMode).url
    }

    "must continue to the NI number when agent details are provided without a client reference" in new Setup(
      UserAnswers(userAnswersId, testUserId, JourneyType.CWF1ST)
        .update(AreYouAnAgentPage, true)
        .update(AgentDetailsPage, AgentDetails("Agent Name", None))
    ) {
      val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual routes.EnterNiNumberController.onPageLoad(userAnswersId, CheckMode).url
    }

    "must redirect to the missing detail for a GET when a mandatory answer has not been given" - {

      def checkMode(route: (String, models.Mode) => Call): Call = route(userAnswersId, CheckMode)

      val mandatoryAnswers = Table[UserAnswers, Call](
        ("answers", "expected redirect"),
        (completeAnswers.delete(AreYouAnAgentPage), checkMode(routes.AreYouAnAgentController.onPageLoad)),
        (completeAnswers.delete(EnterNiNumberPage), checkMode(routes.EnterNiNumberController.onPageLoad)),
        (
          completeAnswers.delete(HaveYouRegisteredForSelfAssessmentPage),
          checkMode(routes.HaveYouRegisteredForSelfAssessmentController.onPageLoad)
        ),
        (completeAnswers.delete(NamePage), checkMode(routes.NameController.onPageLoad)),
        (
          completeAnswers.delete(DoYouHaveAPreviousLastNamePage),
          checkMode(routes.DoYouHaveAPreviousLastNameController.onPageLoad)
        ),
        (completeAnswers.delete(DateOfBirthPage), checkMode(routes.DateOfBirthController.onPageLoad)),
        (completeAnswers.delete(ContactDetailsPage), checkMode(routes.ContactDetailsController.onPageLoad)),
        (
          completeAnswers.delete(HomeAddressPage),
          routes.AddressLookupController.change(AddressType.Home, userAnswersId)
        ),
        (completeAnswers.delete(MoveAddressPage), checkMode(routes.MoveAddressController.onPageLoad)),
        (completeAnswers.delete(AreYouUkResidentPage), checkMode(routes.AreYouUkResidentController.onPageLoad)),
        (
          completeAnswers.delete(DoYouHaveABusinessNamePage),
          checkMode(routes.DoYouHaveABusinessNameController.onPageLoad)
        ),
        (completeAnswers.delete(SelfEmployedWorkPage), checkMode(routes.SelfEmployedWorkController.onPageLoad)),
        (
          completeAnswers.delete(SelfEmploymentStartDatePage),
          checkMode(routes.SelfEmploymentStartDateController.onPageLoad)
        ),
        (completeAnswers.delete(BusinessActivitiesPage), checkMode(routes.BusinessActivitiesController.onPageLoad)),
        (
          completeAnswers.delete(IsBusinessAddressSameAsHomeAddressPage),
          checkMode(routes.IsBusinessAddressSameAsHomeAddressController.onPageLoad)
        ),
        (
          completeAnswers.delete(DoYouWorkForAnotherPersonOrFirmPage),
          checkMode(routes.DoYouWorkForAnotherPersonOrFirmController.onPageLoad)
        )
      )

      forAll(mandatoryAnswers) { (answers, expectedRedirect) =>
        s"for ${expectedRedirect.url}" in new Setup(answers) {
          val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

          status(result) mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual expectedRedirect.url
        }
      }
    }

    "must show 'Enter information' links for a GET when a follow-up answer is outstanding" - {

      def checkMode(route: (String, models.Mode) => Call): Call = route(userAnswersId, CheckMode)
      def address(addressType: AddressType): Call               =
        routes.AddressLookupController.change(addressType, userAnswersId)

      val outstanding = Table[String, UserAnswers, Seq[(String, Call)]](
        ("follow-up", "answers", "expected rows and links"),
        (
          "agent details",
          completeAnswers.update(AreYouAnAgentPage, true),
          Seq(
            "cwf1.agentDetails.fullName.checkYourAnswersLabel"        -> checkMode(
              routes.AgentDetailsController.onPageLoad
            ),
            "cwf1.agentDetails.clientReference.checkYourAnswersLabel" -> checkMode(
              routes.AgentDetailsController.onPageLoad
            ),
            "cwf1.agentAddress.checkYourAnswersLabel"                 -> address(AddressType.Agent)
          )
        ),
        (
          "agent address",
          completeAnswers
            .update(AreYouAnAgentPage, true)
            .update(AgentDetailsPage, AgentDetails("Agent Name", Some("reference"))),
          Seq("cwf1.agentAddress.checkYourAnswersLabel" -> address(AddressType.Agent))
        ),
        (
          "UTR",
          completeAnswers.update(HaveYouRegisteredForSelfAssessmentPage, true),
          Seq("cwf1.enterUTR.checkYourAnswersLabel" -> checkMode(routes.EnterUTRController.onPageLoad))
        ),
        (
          "previous last name",
          completeAnswers.update(DoYouHaveAPreviousLastNamePage, true),
          Seq(
            "cwf1.enterPreviousLastName.checkYourAnswersLabel" -> checkMode(
              routes.EnterPreviousLastNameController.onPageLoad
            )
          )
        ),
        (
          "previous address",
          completeAnswers.update(MoveAddressPage, LocalDate.now().minusYears(1)),
          Seq("cwf1.previousHomeAddress.checkYourAnswersLabel" -> address(AddressType.PreviousHome))
        ),
        (
          "non-EU country",
          completeAnswers.update(AreYouUkResidentPage, false),
          Seq(
            "cwf1.haveYouComeFromNonEuCountry.checkYourAnswersLabel" -> checkMode(
              routes.HaveYouComeFromNonEuCountryController.onPageLoad
            )
          )
        ),
        (
          "business name",
          completeAnswers.update(DoYouHaveABusinessNamePage, true),
          Seq("cwf1.businessName.checkYourAnswersLabel" -> checkMode(routes.BusinessNameController.onPageLoad))
        ),
        (
          "business address",
          completeAnswers.update(IsBusinessAddressSameAsHomeAddressPage, false),
          Seq("cwf1.businessAddress.checkYourAnswersLabel" -> address(AddressType.Business))
        ),
        (
          "person or firm",
          completeAnswers.update(DoYouWorkForAnotherPersonOrFirmPage, true),
          Seq(
            "cwf1.personOrFirmName.checkYourAnswersLabel"    -> checkMode(routes.PersonOrFirmNameController.onPageLoad),
            "cwf1.personOrFirmAddress.checkYourAnswersLabel" -> address(AddressType.PersonOrFirm)
          )
        )
      )

      forAll(outstanding) { (followUp, answers, expected) =>
        s"for $followUp" in new Setup(answers) {
          val result = controllerUnderTest.onPageLoad(userAnswersId)(FakeRequest())

          status(result) mustEqual OK

          val links = displayedRows().flatMap(row => enterInformationLink(row).map(rowLabel(row) -> _))
          links mustBe expected.map((label, call) => label -> call.url)
        }
      }
    }

    "must redirect to the declaration for a POST" in new Setup(completeAnswers) {
      val result = controllerUnderTest.onSubmit(userAnswersId)(FakeRequest())

      status(result) mustEqual SEE_OTHER
      redirectLocation(result).value mustEqual routes.DeclarationController.onPageLoad(userAnswersId).url
    }
  }

  private def rowLabel(row: SummaryListRow): String = row.key.content match {
    case Text(label) => label
    case other       => fail(s"Unexpected row key: $other")
  }

  private def enterInformationLink(row: SummaryListRow): Option[String] = row.value.content match {
    case HtmlContent(html) if html.body.contains("site.enterInformation") =>
      row.actions.toSeq.flatMap(_.items) mustBe empty
      """href="([^"]+)"""".r.findFirstMatchIn(html.body).map(_.group(1))
    case _                                                                => None
  }

  private class Setup(userAnswers: UserAnswers) {
    val stubContent: String            = "Check your answers view"
    val stubView: CheckYourAnswersView = mock

    when(
      stubView.apply(
        any[String],
        any[SummaryList],
        any[SummaryList],
        any[SummaryList],
        any[SummaryList]
      )(any[Request[_]], any[Messages])
    ).thenReturn(Html(stubContent))

    val controllerUnderTest = new CheckYourAnswersController(
      new MockAppControllerComponents(userAnswers),
      stubView
    )

    def displayedRows(): Seq[SummaryListRow] = {
      val summaries = ArgumentCaptor.forClass(classOf[SummaryList])
      verify(stubView).apply(
        eqTo(userAnswersId),
        summaries.capture(),
        summaries.capture(),
        summaries.capture(),
        summaries.capture()
      )(any[Request[_]], any[Messages])
      summaries.getAllValues.asScala.toSeq.flatMap(_.rows)
    }
  }
}
