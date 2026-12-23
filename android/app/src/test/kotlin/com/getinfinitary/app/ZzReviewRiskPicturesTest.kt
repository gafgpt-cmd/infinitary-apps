package com.getinfinitary.app

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.getinfinitary.kit.PhoneReach
import com.getinfinitary.kit.PhoneRequest
import com.getinfinitary.kit.PhoneSession
import com.getinfinitary.kit.PhoneTask
import com.getinfinitary.kit.StandInComputer
import com.getinfinitary.kit.get
import com.getinfinitary.kit.list
import com.getinfinitary.kit.text
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Evidence only, on a short-lived check branch: pictures of a review's risk level.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ZzReviewRiskPicturesTest : PhoneScreenFixture() {
    private val cases by lazy { StandInComputer.recorded("PhoneTaskFacts.generated.json")["cases"].list }
    private val taskList by lazy { StandInComputer.recorded("PhoneTaskList.generated.json") }
    private fun row(name: String, risk: String?): JsonObject {
        val row = cases.single { it["name"].text == name }["row"]!!.jsonObject
        val delivery = row.getValue("delivery").jsonObject
        val facts = when {
            risk == null -> delivery
            name == "a review blocked" -> JsonObject(delivery + ("reviewVerdict" to JsonPrimitive("findings")) + ("reviewRisk" to JsonPrimitive(risk)))
            else -> JsonObject(delivery + ("reviewRisk" to JsonPrimitive(risk)))
        }
        return JsonObject(row + ("delivery" to facts) + ("waitingCardId" to JsonNull))
    }

    private fun record(name: String, risk: String?, file: String) {
        val task = row(name, risk)
        val board = JsonObject(taskList["readings"].list.single { it["name"].text == "one project" }["board"]!!.jsonObject + ("tasks" to JsonArray(listOf(task))))
        inReach(StandInComputer(mapOf(PhoneRequest.`board`.raw to board, PhoneRequest.`detail`.raw to task)))
        compose.onNodeWithTag("tab-tasks").performClick()
        compose.onNodeWithTag("task-${task["id"].text}").performClick()
        compose.onNodeWithTag("task-record").assertIsDisplayed()
        compose.waitForIdle()
        picture("zz-review-risk-$file")
    }

    private fun summary(name: String, risk: String?, file: String, dark: Boolean = false) {
        val task = row(name, risk)
        val computer = StandInComputer(mapOf(PhoneRequest.`detail`.raw to task))
        val session = PhoneSession(mac, { computer }, scope, "1.0.0", decoding = Dispatchers.Main)
        val shown = PhoneTask.read(task)
        compose.setContent { PhoneLook(dark = dark) { CrewSummary(session, shown, listOf(shown), show = {}, open = {}) } }
        session.start()
        until { computer.sent.isNotEmpty() }
        computer.welcome(seq = 0, catchUp = "reload")
        until { computer.answer(); session.reach.value == PhoneReach.InReach }
        until { computer.answer(); showing("crew-summary-review") }
        repeat(5) { computer.answer(); compose.waitForIdle() }
        picture("zz-review-risk-$file")
    }

    @Test @Config(qualifiers = "+en") fun summary_review_low_en() = summary("done and answered", null, "summary-review-low-en")
    @Test @Config(qualifiers = "+en") fun summary_review_medium_en() = summary("done and answered", "medium", "summary-review-medium-en")
    @Test @Config(qualifiers = "+en") fun record_review_high_en() = record("a review blocked", "high", "record-review-high-en")
    @Test @Config(qualifiers = "+fr") fun summary_review_low_fr() = summary("done and answered", null, "summary-review-low-fr")
    @Test @Config(qualifiers = "+fr") fun summary_review_medium_fr() = summary("done and answered", "medium", "summary-review-medium-fr")
    @Test @Config(qualifiers = "+fr") fun record_review_high_fr() = record("a review blocked", "high", "record-review-high-fr")
    @Test @Config(qualifiers = "+b+pt+BR") fun summary_review_low_ptbr() = summary("done and answered", null, "summary-review-low-ptbr")
    @Test @Config(qualifiers = "+b+pt+BR") fun summary_review_medium_ptbr() = summary("done and answered", "medium", "summary-review-medium-ptbr")
    @Test @Config(qualifiers = "+b+pt+BR") fun record_review_high_ptbr() = record("a review blocked", "high", "record-review-high-ptbr")
    @Test @Config(qualifiers = "+es") fun summary_review_low_es() = summary("done and answered", null, "summary-review-low-es")
    @Test @Config(qualifiers = "+es") fun summary_review_medium_es() = summary("done and answered", "medium", "summary-review-medium-es")
    @Test @Config(qualifiers = "+es") fun record_review_high_es() = record("a review blocked", "high", "record-review-high-es")
    @Test @Config(qualifiers = "+pl") fun summary_review_low_pl() = summary("done and answered", null, "summary-review-low-pl")
    @Test @Config(qualifiers = "+pl") fun summary_review_medium_pl() = summary("done and answered", "medium", "summary-review-medium-pl")
    @Test @Config(qualifiers = "+pl") fun record_review_high_pl() = record("a review blocked", "high", "record-review-high-pl")
    @Test @Config(qualifiers = "+b+zh+Hans") fun summary_review_low_zhhans() = summary("done and answered", null, "summary-review-low-zhhans")
    @Test @Config(qualifiers = "+b+zh+Hans") fun summary_review_medium_zhhans() = summary("done and answered", "medium", "summary-review-medium-zhhans")
    @Test @Config(qualifiers = "+b+zh+Hans") fun record_review_high_zhhans() = record("a review blocked", "high", "record-review-high-zhhans")
    @Test @Config(qualifiers = "+ja") fun summary_review_low_ja() = summary("done and answered", null, "summary-review-low-ja")
    @Test @Config(qualifiers = "+ja") fun summary_review_medium_ja() = summary("done and answered", "medium", "summary-review-medium-ja")
    @Test @Config(qualifiers = "+ja") fun record_review_high_ja() = record("a review blocked", "high", "record-review-high-ja")
    @Test @Config(qualifiers = "+fr") fun summary_review_low_fr_dark() = summary("done and answered", null, "summary-review-low-fr-dark", dark = true)
    @Test @Config(qualifiers = "+fr") fun summary_review_medium_fr_dark() = summary("done and answered", "medium", "summary-review-medium-fr-dark", dark = true)
}
