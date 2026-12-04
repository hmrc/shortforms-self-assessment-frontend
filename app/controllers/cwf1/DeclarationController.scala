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
import forms.cwf1.DeclarationFormProvider
import play.api.mvc.{Action, AnyContent}
import views.html.cwf1.DeclarationView

import javax.inject.Inject
import scala.concurrent.Future

class DeclarationController @Inject() (
  val controllerComponents: AppControllerComponents,
  formProvider: DeclarationFormProvider,
  view: DeclarationView
) extends AppController {

  val form = formProvider()

  def onPageLoad(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId) { implicit request =>
    Ok(view(form, journeyId))
  }

  def onSubmit(journeyId: String): Action[AnyContent] = CWF1DataAction(journeyId).async { implicit request =>
    form
      .bindFromRequest()
      .fold(
        formWithErrors => Future.successful(BadRequest(view(formWithErrors, journeyId))),
        _ =>
          Future.successful(
            Redirect(controllers.cwf1.routes.DeclarationController.onPageLoad(journeyId))
          ) // TODO Route to this confirmation Page
      )

  }
}
