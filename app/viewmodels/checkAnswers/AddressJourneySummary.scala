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

package viewmodels.checkAnswers

import models.UserAnswers
import models.address.{AddressDetails, ConfirmedAddress}
import models.cwf1.AddressType
import pages.cwf1.*
import pages.{AddressPage, AgentAddressPage, BusinessAddressPage, HomeAddressPage, PersonOrFirmAddressPage, PreviousHomeAddressPage, QuestionPage}
import play.api.i18n.Messages
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.{HtmlContent, Text}
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist.*

import java.time.LocalDate

object AddressJourneySummary {
  def row(answers: UserAnswers, page: QuestionPage[ConfirmedAddress])(implicit
    messages: Messages
  ): Option[SummaryListRow] =
    val addressConfig = config(answers, page)

    answers.get(page).filter(_.address.isComplete) match {
      case Some(confirmed) =>
        confirmed.address match {
          case AddressDetails(lines, _, postcode, _, _, _) if lines.size >= 2 && postcode.exists(_.trim.nonEmpty) =>
            val addressHtml = HtmlFormat.fill(
              confirmed.address.displayLines.map { line =>
                HtmlFormat.raw(
                  s"<div>${HtmlFormat.escape(line).body}</div>"
                )
              }
            )

            Some(
              SummaryListRowViewModel(
                KeyViewModel(Text(messages(addressConfig.label))),
                ValueViewModel(HtmlContent(addressHtml)),
                page match {
                  case BusinessAddressPage =>
                    val isBusinessAddressSameAsHomeAddress = answers.get(IsBusinessAddressSameAsHomeAddressPage)

                    isBusinessAddressSameAsHomeAddress match {
                      case Some(true) =>
                        Nil
                      case _          =>
                        Seq(
                          ActionItemViewModel(
                            Text(messages("site.change")),
                            addressConfig.changeUrl
                          )
                            .withVisuallyHiddenText(messages(addressConfig.hiddenText))
                            .withAttribute("id" -> addressConfig.id)
                        )
                    }

                  case _ =>
                    Seq(
                      ActionItemViewModel(
                        Text(messages("site.change")),
                        addressConfig.changeUrl
                      )
                        .withVisuallyHiddenText(messages(addressConfig.hiddenText))
                        .withAttribute("id" -> addressConfig.id)
                    )
                }
              )
            )
          case _                                                                                                  => None
        }

      case None =>
        val enterInformationValue =
          ValueViewModel(
            HtmlContent(s"""<a class="govuk-link" href="${addressConfig.changeUrl}">
                            |${messages("site.enterInformation")}
                            |</a>""".stripMargin)
          )

        page match {
          case PersonOrFirmAddressPage =>
            val workForAnother = answers.get(DoYouWorkForAnotherPersonOrFirmPage)

            workForAnother match {
              case Some(true) =>
                Some(
                  SummaryListRowViewModel(
                    KeyViewModel(Text(messages(addressConfig.label))),
                    enterInformationValue
                  )
                )
              case _          => None
            }

          case AgentAddressPage =>
            val areYouAnAgent = answers.get(AreYouAnAgentPage)

            areYouAnAgent match {
              case Some(true) =>
                Some(
                  SummaryListRowViewModel(
                    KeyViewModel(Text(messages(addressConfig.label))),
                    enterInformationValue
                  )
                )
              case _          => None
            }

          case PreviousHomeAddressPage =>
            val moveAddressDate = answers.get(MoveAddressPage)

            moveAddressDate match {
              case Some(moveDate) if !moveDate.isBefore(LocalDate.now().minusYears(3)) =>
                Some(
                  SummaryListRowViewModel(
                    KeyViewModel(Text(messages(addressConfig.label))),
                    enterInformationValue
                  )
                )

              case _ => None
            }

          case BusinessAddressPage =>
            val isBusinessAddressSameAsHomeAddressPage = answers.get(IsBusinessAddressSameAsHomeAddressPage)

            isBusinessAddressSameAsHomeAddressPage match {
              case Some(false) =>
                Some(
                  SummaryListRowViewModel(
                    KeyViewModel(Text(messages(addressConfig.label))),
                    enterInformationValue
                  )
                )
              case _           => None
            }
          case _                   =>
            None
        }
    }
}

private def config(answers: UserAnswers, page: QuestionPage[ConfirmedAddress]): AddressConfig =
  page match {
    case AddressPage             =>
      AddressConfig(
        "sa1.address.checkYourAnswersLabel",
        "sa1.address.change.hidden",
        controllers.sa1.routes.AddressLookupController.change(answers.id).url,
        "address"
      )
    case AgentAddressPage        =>
      AddressConfig(
        "cwf1.agentAddress.checkYourAnswersLabel",
        "cwf1.agentAddress.change.hidden",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Agent, answers.id).url,
        "agent-address"
      )
    case HomeAddressPage         =>
      AddressConfig(
        "cwf1.homeAddress.checkYourAnswersLabel",
        "cwf1.homeAddress.change.hidden",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Home, answers.id).url,
        "home-address"
      )
    case PreviousHomeAddressPage =>
      AddressConfig(
        "cwf1.previousHomeAddress.checkYourAnswersLabel",
        "cwf1.previousHomeAddress.change.hidden",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PreviousHome, answers.id).url,
        "previous-home-address"
      )
    case BusinessAddressPage     =>
      AddressConfig(
        "cwf1.businessAddress.checkYourAnswersLabel",
        "cwf1.businessAddress.change.hidden",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.Business, answers.id).url,
        "business-address"
      )
    case PersonOrFirmAddressPage =>
      AddressConfig(
        "cwf1.personOrFirmAddress.checkYourAnswersLabel",
        "cwf1.personOrFirmAddress.change.hidden",
        controllers.cwf1.routes.AddressLookupController.change(AddressType.PersonOrFirm, answers.id).url,
        "person-or-firm-address"
      )
  }

private case class AddressConfig(
  label: String,
  hiddenText: String,
  changeUrl: String,
  id: String
)
