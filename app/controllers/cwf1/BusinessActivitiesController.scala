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
import forms.cwf1.BusinessActivitiesFormProvider
import models.cwf1.BusinessActivities
import models.Mode
import navigation.Cwf1Navigator
import pages.cwf1.BusinessActivitiesPage
import play.api.mvc.{Action, AnyContent}
import repositories.SessionRepository
import views.html.cwf1.BusinessActivitiesView

import javax.inject.Inject
import scala.concurrent.Future

class BusinessActivitiesController @Inject()(
                                              val controllerComponents: AppControllerComponents,
                                        sessionRepository: SessionRepository,
                                        navigator: Cwf1Navigator,
                                        formProvider: BusinessActivitiesFormProvider,
                                        view: BusinessActivitiesView
                                      )extends AppController {

  val form = formProvider()

  def onPageLoad(journeyId: String, mode: Mode): Action[AnyContent] = CWF1DataAction(journeyId) {
    implicit request =>

      val preparedForm = request.userAnswers.get(BusinessActivitiesPage) match {
        case None => form
        case Some(value) => form.fill(value)
      }

      Ok(view(preparedForm, journeyId, mode))
  }

  def onSubmit(journeyId: String, mode: Mode): Action[AnyContent] = CWF1DataAction(journeyId).async {
    implicit request =>

      form.bindFromRequest().fold(
        formWithErrors =>
          Future.successful(BadRequest(view(formWithErrors, journeyId, mode))),

        value =>
          for {
            updatedAnswers <- Future.fromTry(request.userAnswers.set(BusinessActivitiesPage, value))
          } yield {
            if (value.contains(BusinessActivities.Other) && value.size > 1) {
              BadRequest(
                view(
                  form.fill(value).withError("value", "cwf1.businessActivities.error.invalidSelection"),
                  journeyId,
                  mode
                )
              )
            }
            else {
              sessionRepository.set(updatedAnswers)
              Redirect(navigator.nextPage(BusinessActivitiesPage, mode, updatedAnswers))
            }
          }
      )
  }
}
