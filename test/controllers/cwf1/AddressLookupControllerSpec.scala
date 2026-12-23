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

import base.SpecBase
import config.AddressLookupConfiguration
import connectors.AddressLookupConnector
import controllers.MockAppControllerComponents
import models.{CheckMode, JourneyType, Mode, NormalMode, UserAnswers}
import models.cwf1.AddressType
import models.address.{AddressDetails, ConfirmedAddress, Country}
import navigation.Cwf1Navigator
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.{any, eq as eqTo}
import org.mockito.Mockito.{mock, verify, verifyNoInteractions, when}
import pages.{AgentAddressPage, BusinessAddressPage, HomeAddressPage, Page, PersonOrFirmAddressPage, PreviousHomeAddressPage}
import pages.cwf1.*
import play.api.libs.json.{JsObject, Json}
import play.api.mvc.{Call, RequestHeader, Result}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import repositories.SessionRepository
import uk.gov.hmrc.http.HeaderCarrier
import ch.qos.logback.classic.Level
import play.api.Logger
import uk.gov.hmrc.play.bootstrap.tools.LogCapturing

import java.time.LocalDate
import scala.concurrent.Future

class AddressLookupControllerSpec extends SpecBase with LogCapturing {

  private def mustFailAndLogError(message: String)(result: => Future[Result]): Throwable = {
    var failure: Throwable = null
    withCaptureOfLoggingFrom(Logger(classOf[AddressLookupController])) { logs =>
      failure = result.failed.futureValue
      logs.filter(_.getLevel == Level.ERROR).map(_.getMessage) mustBe List(message)
    }
    failure
  }

  private val addressTypes = Seq(
    (AddressType.Agent, AgentAddressPage, "cwf1.agentAddress", "agent"),
    (AddressType.Home, HomeAddressPage, "cwf1.homeAddress", "home"),
    (AddressType.PreviousHome, PreviousHomeAddressPage, "cwf1.previousHomeAddress", "previous-home"),
    (AddressType.Business, BusinessAddressPage, "cwf1.businessAddress", "business"),
    (AddressType.PersonOrFirm, PersonOrFirmAddressPage, "cwf1.personOrFirmAddress", "person-firm")
  )

  private val noAnswers: UserAnswers = UserAnswers(userAnswersId, testUserId, JourneyType.CWF1ST)

  private val allAddressesAskedFor: UserAnswers = noAnswers
    .update(AreYouAnAgentPage, true)
    .update(MoveAddressPage, LocalDate.now())
    .update(IsBusinessAddressSameAsHomeAddressPage, false)
    .update(DoYouWorkForAnotherPersonOrFirmPage, true)

  private val screenedAddresses = Seq[(AddressType, UserAnswers, Mode => Call)](
    (
      AddressType.Agent,
      noAnswers.update(AreYouAnAgentPage, false),
      routes.AreYouAnAgentController.onPageLoad(userAnswersId, _)
    ),
    (
      AddressType.PreviousHome,
      noAnswers.update(MoveAddressPage, LocalDate.now().minusYears(3).minusDays(1)),
      routes.MoveAddressController.onPageLoad(userAnswersId, _)
    ),
    (
      AddressType.Business,
      noAnswers.update(IsBusinessAddressSameAsHomeAddressPage, true),
      routes.IsBusinessAddressSameAsHomeAddressController.onPageLoad(userAnswersId, _)
    ),
    (
      AddressType.PersonOrFirm,
      noAnswers.update(DoYouWorkForAnotherPersonOrFirmPage, false),
      routes.DoYouWorkForAnotherPersonOrFirmController.onPageLoad(userAnswersId, _)
    )
  )

  "AddressLookupController" - {
    "must start the Home address journey without any screener question answered" in new Setup {
      override def userAnswers: UserAnswers = noAnswers

      val result = startJourney(AddressType.Home, changing = false)

      status(result) mustBe SEE_OTHER
      redirectLocation(result).value mustBe alfUrl
    }

    screenedAddresses.foreach { (addressType, notAskedFor, screenerQuestion) =>
      Seq("answered so that the address is not asked for" -> notAskedFor, "NOT answered at all" -> noAnswers).foreach {
        (scenario, answers) =>
          Seq(false, true).foreach { changing =>
            val mode: Mode = if (changing) CheckMode else NormalMode

            s"for the $addressType address in $mode must redirect to its screener question when it was $scenario" in new Setup {
              override def userAnswers: UserAnswers = answers

              val startResult = startJourney(addressType, changing)

              status(startResult) mustBe SEE_OTHER
              redirectLocation(startResult).value mustBe screenerQuestion(mode).url

              val callbackResult = confirmAddress(addressType, changing)

              status(callbackResult) mustBe SEE_OTHER
              redirectLocation(callbackResult).value mustBe screenerQuestion(mode).url

              verifyNoInteractions(mockConfiguration, mockConnector, mockSessionRepository, mockNavigator)
            }
          }
      }
    }

    addressTypes.foreach { (addressType, page, messagePrefix, segment) =>
      s"for the $addressType address" - {
        Seq(false, true).foreach { changing =>
          val actionName = if (changing) "change" else "start"

          s"$actionName must initialise ALF with the $addressType callback, wording and CWF1 landing page" in new Setup {
            val result = startJourney(addressType, changing)

            status(result) mustBe SEE_OTHER
            redirectLocation(result).value mustBe alfUrl
            val callback =
              if (changing) routes.AddressLookupController.callbackChange(addressType, userAnswersId)
              else routes.AddressLookupController.callback(addressType, userAnswersId)
            callback.url must include(s"/$segment/")
            verify(mockConfiguration).apply(
              eqTo(callback),
              eqTo(routes.StartController.onPageLoad()),
              eqTo(messagePrefix)
            )(any[RequestHeader])
            verify(mockConnector).initialise(eqTo(configuration))(any[HeaderCarrier])
            verifyNoInteractions(mockSessionRepository, mockNavigator)
          }

          s"$actionName must log and fail when ALF initialisation fails" in new Setup {
            when(mockConnector.initialise(any[JsObject])(any[HeaderCarrier]))
              .thenReturn(Future.failed(new RuntimeException("ALF unavailable")))

            mustFailAndLogError(s"Failed to initialise the CWF1 $addressType address lookup journey")(
              startJourney(addressType, changing)
            ).getMessage mustBe "ALF unavailable"
          }

          val callbackName = if (changing) "callbackChange" else "callback"
          val mode: Mode   = if (changing) CheckMode else NormalMode

          s"$callbackName must save only the $addressType address and continue in $mode" in new Setup {
            val result = confirmAddress(addressType, changing)

            status(result) mustBe SEE_OTHER
            redirectLocation(result).value mustBe nextPage.url
            verify(mockConnector).getAddress(eqTo("alf-id"))(any[HeaderCarrier])
            val saved = capturedAnswers()
            saved.get(page).value mustBe confirmed
            addressTypes.map(_._2).filterNot(_ == page).foreach(other => saved.get(other) mustBe None)
            verify(mockNavigator).nextPage(eqTo(page), eqTo(mode), eqTo(saved))
          }

          Seq("", " ").foreach { missingId =>
            s"$callbackName must log and fail without calling ALF or saving when the ID is '$missingId'" in new Setup {
              mustFailAndLogError(s"Failed to retrieve or save the confirmed CWF1 $addressType address")(
                confirmAddress(addressType, changing, missingId)
              ) mustBe an[IllegalArgumentException]
              verifyNoInteractions(mockConnector, mockSessionRepository)
            }
          }

          s"$callbackName must log and fail without continuing when saving fails" in new Setup {
            when(mockSessionRepository.set(any[UserAnswers]))
              .thenReturn(Future.failed(new RuntimeException("Mongo unavailable")))

            mustFailAndLogError(s"Failed to retrieve or save the confirmed CWF1 $addressType address")(
              confirmAddress(addressType, changing)
            ).getMessage mustBe "Mongo unavailable"
            verifyNoInteractions(mockNavigator)
          }
        }
      }
    }
  }

  trait Setup {
    val alfUrl: String              = "http://localhost:9028/lookup-address/test-alf-journey"
    val nextPage: Call              = Call(GET, "/next-page")
    val configuration: JsObject     = Json.obj("version" -> 2)
    val confirmed: ConfirmedAddress = ConfirmedAddress(
      AddressDetails(
        Seq("1 Test Street"),
        town = Some("Town"),
        postcode = Some("AA1 1AA"),
        country = Some(Country("GB", "United Kingdom"))
      ),
      auditRef = "audit-reference",
      id = Some("GB-address-id")
    )

    def userAnswers: UserAnswers = allAddressesAskedFor

    val mockConfiguration: AddressLookupConfiguration = mock(classOf[AddressLookupConfiguration])
    val mockConnector: AddressLookupConnector         = mock(classOf[AddressLookupConnector])
    val mockSessionRepository: SessionRepository      = mock(classOf[SessionRepository])
    val mockNavigator: Cwf1Navigator                  = mock(classOf[Cwf1Navigator])

    when(mockConfiguration.apply(any[Call], any[Call], any[String])(any[RequestHeader]))
      .thenReturn(configuration)
    when(mockConnector.initialise(any[JsObject])(any[HeaderCarrier])).thenReturn(Future.successful(alfUrl))
    when(mockConnector.getAddress(any[String])(any[HeaderCarrier])).thenReturn(Future.successful(confirmed))
    when(mockSessionRepository.set(any[UserAnswers])).thenReturn(Future.successful(true))
    when(mockNavigator.nextPage(any[Page], any[Mode], any[UserAnswers])).thenReturn(nextPage)

    lazy val controller = new AddressLookupController(
      new MockAppControllerComponents(userAnswers),
      mockConnector,
      mockConfiguration,
      mockSessionRepository,
      mockNavigator
    )

    def startJourney(addressType: AddressType, changing: Boolean): Future[Result] =
      if (changing) controller.change(addressType, userAnswersId)(FakeRequest(GET, "/"))
      else controller.start(addressType, userAnswersId)(FakeRequest(GET, "/"))

    def confirmAddress(addressType: AddressType, changing: Boolean, id: String = "alf-id"): Future[Result] =
      if (changing) controller.callbackChange(addressType, userAnswersId, id)(FakeRequest(GET, "/"))
      else controller.callback(addressType, userAnswersId, id)(FakeRequest(GET, "/"))

    def capturedAnswers(): UserAnswers = {
      val captor = ArgumentCaptor.forClass(classOf[UserAnswers])
      verify(mockSessionRepository).set(captor.capture())
      captor.getValue
    }
  }
}
