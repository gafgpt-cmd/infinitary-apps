package com.getinfinitary.app

import android.app.Application
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.getinfinitary.kit.PhoneMessages
import com.getinfinitary.kit.PhoneReach
import com.getinfinitary.kit.PhoneRequest
import com.getinfinitary.kit.PhoneSession
import com.getinfinitary.kit.PhoneTask
import com.getinfinitary.kit.StandInComputer
import com.getinfinitary.kit.get
import com.getinfinitary.kit.list
import com.getinfinitary.kit.text
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Evidence only, on a short-lived check branch: pictures of the crew summary's footer.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ZzSummaryFooterPicturesTest : PhoneScreenFixture() {
    private val recorded by lazy { StandInComputer.recorded("PhoneTaskFacts.generated.json")["cases"].list }

    private fun row(name: String, model: String? = null, branch: String? = null): JsonObject {
        val row = recorded.single { it["name"].text == name }["row"]!!.jsonObject
        val delivery = row["delivery"]!!.jsonObject
        return JsonObject(buildMap<String, JsonElement> {
            putAll(row)
            put("waitingCardId", JsonNull)
            model?.let { put("model", JsonPrimitive(it)) }
            branch?.let {
                put("repo", JsonObject(row["repo"]!!.jsonObject + ("branch" to JsonPrimitive(it))))
                put("delivery", JsonObject(delivery + ("changeLabel" to JsonPrimitive(it))))
            }
        })
    }

    private fun summary(task: JsonObject, file: String, dark: Boolean = false) {
        val computer = StandInComputer(mapOf(PhoneRequest.`detail`.raw to task))
        val session = PhoneSession(mac, { computer }, scope, "1.0.0", decoding = Dispatchers.Main)
        val shown = PhoneTask.read(task)
        compose.setContent { PhoneLook(dark = dark) { CrewSummary(session, shown, listOf(shown), show = {}, open = {}) } }
        session.start()
        until { computer.sent.isNotEmpty() }
        computer.welcome(seq = 0, catchUp = "reload")
        until { computer.answer(); session.reach.value == PhoneReach.InReach }
        until { computer.answer(); showing("crew-summary-checks") }
        repeat(5) { computer.answer(); compose.waitForIdle() }
        picture("zz-footer-$file")
        val label = compose.onNodeWithText(PhoneMessages.`uiTaskFactsModel`().uppercase(), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val bottom = listOf("crew-summary-model", "crew-summary-change", "crew-summary-checks")
            .map { compose.onNodeWithTag(it, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.bottom }.max()
        File("build/outputs/roborazzi/zz-footer-$file.txt").writeText("${label.top.toInt()} ${bottom.toInt()}\n")
    }

    private val longModel = "google-antigravity/gemini-pro-orchestrator-neon"
    private val longBranch = "inf/keep-the-pull-request-number-whole-in-androids-59ff"

    @Test fun passed_en() = summary(row("waiting for your merge"), "passed-en")
    @Test @Config(qualifiers = "+fr") fun passed_fr() = summary(row("waiting for your merge"), "passed-fr")
    @Test @Config(qualifiers = "+b+pt+BR") fun passed_ptbr() = summary(row("waiting for your merge"), "passed-ptbr")
    @Test @Config(qualifiers = "+b+pt+BR") fun passed_ptbr_dark() = summary(row("waiting for your merge"), "passed-ptbr-dark", dark = true)
    @Test @Config(qualifiers = "+es") fun passed_es() = summary(row("waiting for your merge"), "passed-es")
    @Test @Config(qualifiers = "+pl") fun passed_pl() = summary(row("waiting for your merge"), "passed-pl")
    @Test fun long_model_en() = summary(row("waiting for your merge", model = longModel), "long-model-en")
    @Test @Config(qualifiers = "+b+pt+BR") fun long_model_ptbr() = summary(row("waiting for your merge", model = longModel), "long-model-ptbr")
    @Test fun long_branch_en() = summary(row("a branch with no reading", model = longModel, branch = longBranch), "long-branch-en")
    @Test fun short_branch_en() = summary(row("a branch with no reading"), "short-branch-en")
}
