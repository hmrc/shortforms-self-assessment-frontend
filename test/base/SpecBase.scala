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

package base

import models.{JourneyType, UserAnswers}
import org.scalatest.concurrent.{IntegrationPatience, ScalaFutures}
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatest.{OptionValues, TryValues}
import play.api.Application
import play.api.i18n.{Messages, MessagesApi}
import play.api.libs.json.Writes
import play.api.test.FakeRequest
import queries.Settable

import java.time.{Clock, Instant, ZoneId}
import scala.concurrent.ExecutionContext

trait SpecBase
    extends AnyFreeSpec
    with Matchers
    with TryValues
    with OptionValues
    with ScalaFutures
    with IntegrationPatience {

  implicit val ec: ExecutionContext = ExecutionContext.global

  val unixEpoch: Instant = Instant parse "1970-01-01T00:00:00Z"
  val testZone: ZoneId   = ZoneId of "Europe/London"
  val testClock: Clock   = Clock.fixed(unixEpoch, testZone)

  val userAnswersId: String = "test-journey-id"
  val testUserId: String    = "test-user-id"

  def emptyUserAnswers: UserAnswers = UserAnswers(userAnswersId, testUserId, JourneyType.SA1)

  def messages(app: Application): Messages = app.injector.instanceOf[MessagesApi].preferred(FakeRequest())

  extension (userAnswers: UserAnswers) {
    def update[A: Writes](key: Settable[A], value: A): UserAnswers = userAnswers.set(key, value).success.value

    def delete[A](key: Settable[A]): UserAnswers = userAnswers.remove(key).success.value
  }
}
