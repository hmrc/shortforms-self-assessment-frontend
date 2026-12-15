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

import controllers.{AppController, AppControllerComponents}
import play.api.mvc.{Action, AnyContent}
import viewmodels.checkAnswers.cwf1.CheckYourAnswersSummary
import views.html.cwf1.CheckYourAnswersView

import javax.inject.Inject

class CheckYourAnswersController @Inject() (
  val controllerComponents: AppControllerComponents,
  view: CheckYourAnswersView
) extends AppController {

  def onPageLoad(journeyId: String): Action[AnyContent] =
    CWF1DataAction(journeyId) { implicit request =>

      val ua = request.userAnswers

      (
        for {
          agentDetailsSummary     <- CheckYourAnswersSummary.agentDetailsRows(ua)
          personalDetailsSummary  <- CheckYourAnswersSummary.personalDetailsRows(ua)
          businessDetailsSummary  <- CheckYourAnswersSummary.businessDetailsRows(ua)
          businessActivitySummary <- CheckYourAnswersSummary.businessActivityRows(ua)
        } yield Ok(
          view(
            journeyId,
            agentDetailsSummary,
            personalDetailsSummary,
            businessDetailsSummary,
            businessActivitySummary
          )
        )
      ).fold(
        call => Redirect(call),
        identity
      )
    }

  def onSubmit(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId) { implicit request =>
    Redirect(controllers.cwf1.routes.DeclarationController.onPageLoad(journeyId))
  }
}
