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

import com.google.inject.Inject
import controllers.{AppController, AppControllerComponents}
import models.{CheckMode, UserAnswers}
import pages.AddressPage
import play.api.i18n.Messages
import play.api.mvc.{Action, AnyContent, Call}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryList
import viewmodels.checkAnswers.AddressJourneySummary
import viewmodels.checkAnswers.sa1.*
import viewmodels.govuk.summarylist.*
import views.html.sa1.CheckYourAnswersView

class CheckYourAnswersController @Inject() (
  val controllerComponents: AppControllerComponents,
  view: CheckYourAnswersView
) extends AppController {

  def onPageLoad(journeyId: String): Action[AnyContent] =
    SA1DataAction(journeyId) { implicit request =>

      val ua = request.userAnswers

      (
        for {
          personalDetailsSummary    <- personalDetailsRows(ua)
          applicationDetailsSummary <- applicationDetailsRows(ua)
        } yield Ok(
          view(
            journeyId,
            personalDetailsSummary,
            applicationDetailsSummary
          )
        )
      ).fold(
        call => Redirect(call),
        identity
      )
    }

  def onSubmit(journeyId: String): Action[AnyContent] =
    SA1DataAction(journeyId) { implicit request =>
      Redirect(controllers.sa1.routes.DeclarationController.onPageLoad(journeyId))
    }

  private def applicationDetailsRows(ua: UserAnswers)(implicit messages: Messages): Either[Call, SummaryList] =
    WhyTaxReturnSummary
      .rows(ua)
      .toRight(controllers.sa1.routes.WhyTaxReturnController.onPageLoad(ua.id, CheckMode))
      .map(SummaryListViewModel(_))

  private def personalDetailsRows(userAnswers: UserAnswers)(implicit messages: Messages): Either[Call, SummaryList] =
    for {
      nameRows            <- NameSummary
                               .rows(userAnswers)
                               .toRight(controllers.sa1.routes.NameController.onPageLoad(userAnswers.id, CheckMode))
      previousLastNameRow <-
        AddPreviousLastNameSummary
          .row(userAnswers)
          .toRight(controllers.sa1.routes.AddPreviousLastNameController.onPageLoad(userAnswers.id, CheckMode))
      dateOfBirthRow      <- DateOfBirthSummary
                               .row(userAnswers)
                               .toRight(controllers.sa1.routes.DateOfBirthController.onPageLoad(userAnswers.id, CheckMode))
      contactDetailsRows  <-
        ContactDetailsSummary
          .rows(userAnswers)
          .toRight(controllers.sa1.routes.ContactDetailsController.onPageLoad(userAnswers.id, CheckMode))

      addressRow       <- AddressJourneySummary
                            .row(userAnswers, AddressPage)
                            .toRight(controllers.sa1.routes.AddressLookupController.change(userAnswers.id))
      moveAddressRow   <- MoveAddressSummary
                            .row(userAnswers)
                            .toRight(controllers.sa1.routes.MoveAddressController.onPageLoad(userAnswers.id, CheckMode))
      doYouHaveNinoRow <-
        DoYouHaveANinoSummary
          .row(userAnswers)
          .toRight(controllers.sa1.routes.DoYouHaveANinoController.onPageLoad(userAnswers.id, CheckMode))
    } yield SummaryListViewModel(
      nameRows ++
        Seq(previousLastNameRow) ++
        EnterPreviousLastNameSummary.rows(userAnswers) ++
        Seq(dateOfBirthRow) ++
        Seq(addressRow) ++
        Seq(moveAddressRow) ++
        contactDetailsRows ++
        Seq(doYouHaveNinoRow) ++
        EnterNationalInsuranceNumberSummary.row(userAnswers) ++
        NoNinoReasonSummary.row(userAnswers)
    )
}
