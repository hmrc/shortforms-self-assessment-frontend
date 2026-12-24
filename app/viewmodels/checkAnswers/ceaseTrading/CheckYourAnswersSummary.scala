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

package viewmodels.checkAnswers.ceaseTrading

import controllers.ceaseTrading.routes
import models.{CheckMode, UserAnswers}
import models.ceaseTrading.AddressType
import pages.{AgentAddressPage, EnterNiNumberPage, HomeAddressPage, PreviousHomeAddressPage, QuestionPage}
import pages.ceaseTrading.*
import play.api.i18n.Messages
import play.api.libs.json.Reads
import play.api.mvc.Call
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.{SummaryList, SummaryListRow}
import viewmodels.checkAnswers.AddressJourneySummary
import viewmodels.govuk.all.SummaryListViewModel

import java.time.LocalDate

object CheckYourAnswersSummary {

  private val PreviousAddressYears = 3L

//  def isComplete(ua: UserAnswers)(implicit messages: Messages): Boolean =
//    (
//      for {
//        _ <- stoppingSelfAssessmentRows(ua)
//        _ <- personalInformationRows(ua)
//      } yield ()
//    ).isRight

  def agentDetailsRows(ua: UserAnswers)(implicit messages: Messages): Either[Call, SummaryList] = {

    val isAgent = ua.get(AreYouAnAgentPage).contains(true)

    Right(
      SummaryListViewModel(
        AreYouAnAgentSummary.row(ua).toSeq ++
          rowsWhen(isAgent)(AgentDetailsSummary.rows(ua).getOrElse(Seq.empty)) ++
          rowsWhen(isAgent)(AddressJourneySummary.row(ua, AgentAddressPage))
      )
    )
  }

  def stoppingSelfAssessmentRows(ua: UserAnswers)(implicit messages: Messages): Either[Call, SummaryList] =
    for {
      whyStopSelfEmploymentRow <- mandatory(WhyStopSelfEmploymentPage, ua)(
                                    WhyStopSelfEmploymentSummary.row(ua),
                                    routes.WhyStopSelfEmploymentController.onPageLoad(ua.id, CheckMode)
                                  )

      selfEmploymentStopDateRow <- mandatory(SelfEmploymentStopDatePage, ua)(
                                     SelfEmploymentStopDateSummary.row(ua),
                                     routes.SelfEmploymentStopDateController.onPageLoad(ua.id, CheckMode)
                                   )

      tradeRow <- mandatory(TradePage, ua)(
                    TradeSummary.row(ua),
                    routes.TradeController.onPageLoad(ua.id, CheckMode)
                  )

    } yield SummaryListViewModel(
      Seq(
        whyStopSelfEmploymentRow,
        selfEmploymentStopDateRow,
        tradeRow
      )
    )

  def personalInformationRows(ua: UserAnswers)(implicit messages: Messages): Either[Call, SummaryList] = {

    val hasUtr          = ua.get(DoYouHaveUtrPage).contains(true)
    val hasPreviousName = ua.get(DoYouHavePreviousNamePage).contains(true)
    val movedRecently   = ua.get(MoveAddressPage).exists(movedWithinPreviousAddressPeriod)

    for {
      enterNiNumberRow <- mandatory(EnterNiNumberPage, ua)(
                            EnterNiNumberSummary.row(ua),
                            routes.EnterNiNumberController.onPageLoad(ua.id, CheckMode)
                          )

      nameRow <- mandatory(NamePage, ua)(
                   NameSummary.row(ua),
                   routes.NameController.onPageLoad(ua.id, CheckMode)
                 )

      dateOfBirthRow <- mandatory(DateOfBirthPage, ua)(
                          DateOfBirthSummary.row(ua),
                          routes.DateOfBirthController.onPageLoad(ua.id, CheckMode)
                        )

      homeAddressRows <- Either.cond(
                           ua.get(HomeAddressPage).exists(_.address.isComplete),
                           AddressJourneySummary.row(ua, HomeAddressPage).toSeq,
                           routes.AddressLookupController.change(AddressType.Home, ua.id)
                         )

      moveAddressRow <- mandatory(MoveAddressPage, ua)(
                          MoveAddressSummary.row(ua),
                          routes.MoveAddressController.onPageLoad(ua.id, CheckMode)
                        )

      contactDetailsRows <- mandatory(ContactDetailsPage, ua)(
                              ContactDetailsSummary.rows(ua),
                              routes.ContactDetailsController.onPageLoad(ua.id, CheckMode)
                            )

    } yield SummaryListViewModel(
      Seq(enterNiNumberRow) ++
        DoYouHaveUtrSummary.row(ua).toSeq ++
        rowsWhen(hasUtr)(EnterUTRSummary.row(ua).getOrElse(Seq.empty)) ++
        Seq(nameRow) ++
        DoYouHavePreviousNameSummary.row(ua).toSeq ++
        rowsWhen(hasPreviousName)(EnterPreviousNameSummary.row(ua)) ++
        Seq(dateOfBirthRow) ++
        homeAddressRows ++
        Seq(moveAddressRow) ++
        rowsWhen(movedRecently)(AddressJourneySummary.row(ua, PreviousHomeAddressPage)) ++
        contactDetailsRows
    )
  }

  private def mandatory[A: Reads, B](page: QuestionPage[A], ua: UserAnswers)(
    row: Option[B],
    changeCall: => Call
  ): Either[Call, B] =
    row.filter(_ => ua.get(page).isDefined).toRight(changeCall)

  private def rowsWhen(applies: Boolean)(rows: => IterableOnce[SummaryListRow]): Seq[SummaryListRow] =
    if (applies) Seq.from(rows) else Seq.empty

  private def movedWithinPreviousAddressPeriod(moveDate: LocalDate): Boolean =
    !moveDate.isBefore(LocalDate.now().minusYears(PreviousAddressYears))
}
