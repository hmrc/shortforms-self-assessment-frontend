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

package models.cwf1.submission

import models.UserAnswers
import pages.cwf1.{AreYouUkResidentPage, HaveYouComeFromNonEuCountryPage}

enum CountryOfOrigin {
  case UkResident
  case CameFromEu
  case FromOutsideEu
}

object CountryOfOrigin {

  def get(ua: UserAnswers): Either[String, CountryOfOrigin] =
    ua
      .getEither(AreYouUkResidentPage)
      .flatMap { isUkResident =>
        if isUkResident then Right(UkResident)
        else
          ua
            .getEither(HaveYouComeFromNonEuCountryPage)
            .map { isFromOutsideEu =>
              if isFromOutsideEu then FromOutsideEu else CameFromEu
            }
      }
}
