package com.codeair.mhe.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalView
import androidx.core.view.drawToBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.codeair.mhe.model.AgentKind
import com.codeair.mhe.model.ActivityItem
import com.codeair.mhe.model.ChatMessage
import com.codeair.mhe.model.ExecutionMode
import com.codeair.mhe.model.Project
import com.codeair.mhe.model.ProviderProfile
import com.codeair.mhe.model.ProviderKind
import com.codeair.mhe.network.ConnectionValidation
import com.codeair.mhe.ui.theme.PocketTheme
import java.io.File
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DeskRenderTest {
    @get:Rule val ui = createComposeRule()

    @Test @Config(qualifiers = "w800dp-h360dp-land-notnight-mdpi")
    fun terminalRestoresDraftWithoutExecutingIt() {
        val restore = androidx.compose.ui.test.junit4.StateRestorationTester(ui)
        val submitted = mutableListOf<String>()
        var running by mutableStateOf(false)
        var session by mutableStateOf("one")
        restore.setContent {
            PocketTheme {
                TerminalScreen(emptyList(), running, { submitted.add(it) }, onClear = {}, onToggleTheme = {}, activeSessionId = session,
                    themeMode = com.codeair.mhe.ui.theme.AppThemeMode.LIGHT)
            }
        }
        ui.onNode(hasSetTextAction()).performTextInput("git status")
        restore.emulateSavedInstanceStateRestore()
        ui.onNode(hasSetTextAction()).assertTextContains("git status", substring = true)
        ui.runOnIdle { Assert.assertTrue(submitted.isEmpty()) }
        ui.onNode(hasSetTextAction()).performImeAction()
        ui.runOnIdle { Assert.assertEquals(listOf("git status"), submitted) }
        ui.runOnIdle { running = true }
        ui.onNode(hasSetTextAction()).performTextInput("interactive input")
        restore.emulateSavedInstanceStateRestore()
        ui.onNode(hasSetTextAction()).assertTextEquals("")
        ui.runOnIdle { running = false }
        ui.onNode(hasSetTextAction()).performTextInput("first session draft")
        ui.runOnIdle { session = "two" }
        ui.onNode(hasSetTextAction()).assert(!hasText("first session draft", substring = true))
    }

    @Test @Config(qualifiers = "w840dp-h860dp-notnight-mdpi") fun resizeKeepsDraftAndNavigation() {
        var width by mutableIntStateOf(360)
        ui.setContent {
            PocketTheme {
                Box(Modifier.size(width.dp, if (width == 360) 800.dp else 320.dp)) {
                    AdaptiveDesk(listOf("Home", "Settings"), "Home", { it }, { Icons.Default.Home }, {}) {
                        HomeScreen(onProjects = {}, onTerminal = {}, onResumeProject = {},
                            executionMode = ExecutionMode.BUILD, projectName = "Test", branch = "main",
                            agentKind = AgentKind.CLAUDE_CODE, modelName = "", onOpenDrawer = {},
                            onNewProject = {}, onStartPrompt = {})
                    }
                }
            }
        }
        ui.onNode(hasSetTextAction()).performTextInput("keep this draft")
        for (next in listOf(800, 550, 360)) {
            ui.runOnIdle { width = next }
            if (next != 360) ui.onNodeWithText("Resume").assertIsDisplayed()
            else ui.onNodeWithText("CONTINUE SESSION").assertIsDisplayed()
            ui.onNodeWithText("keep this draft").assertIsDisplayed()
            ui.onNodeWithContentDescription("Send").assertIsDisplayed()
            ui.onNode(hasText("Settings") or hasContentDescription("Settings")).assertIsDisplayed()
        }
    }

    private fun capture(name: String, content: @Composable () -> Unit) {
        lateinit var view: android.view.View
        ui.setContent {
            view = LocalView.current
            PocketTheme(com.codeair.mhe.ui.theme.AppThemeMode.LIGHT) { content() }
        }
        val image = ui.runOnIdle { view.drawToBitmap() }
        File("build/screens/$name.png").apply { parentFile.mkdirs() }.outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test @Config(qualifiers = "w390dp-h820dp-notnight-mdpi") fun terminal() {
        capture("terminal") {
            TerminalScreen(emptyList(), false, {}, onClear = {}, onToggleTheme = {},
                themeMode = com.codeair.mhe.ui.theme.AppThemeMode.LIGHT)
        }
        ui.onNodeWithText("Codizy Terminal ready", substring = true).assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w360dp-h320dp-port-notnight-mdpi") fun conversation() {
        capture("conversation") {
            androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
                androidx.compose.foundation.layout.Column {
                    MessageBubble(ChatMessage(fromUser = true, text = "How can I check my changes?"), onRunInTerminal = {}, onOpenAttachment = {})
                    MessageBubble(ChatMessage(fromUser = false, text = "Open Changes to review each file. You can keep the changes or undo them before continuing."), onRunInTerminal = {}, onOpenAttachment = {})
                }
            }
        }
        ui.onNodeWithContentDescription("Copy response").assertIsDisplayed()
    }

    @Test fun chatSkipsEmptyActivityAndKeepsRealStepsExpandable() {
        val greeting = ChatMessage(fromUser = false, text = "", workItems = listOf(ActivityItem("Think", "test thought")))
        var block by mutableStateOf(greeting)
        ui.setContent { PocketTheme { WorkBlockCard(block, taskStartedAtMillis = 1L, checkpointSaved = true) } }
        ui.onNodeWithContentDescription("Expand activity").assertDoesNotExist()
        ui.onNodeWithText("Checkpoint", substring = true).assertDoesNotExist()
        ui.onNodeWithText("Done.").assertDoesNotExist()
        ui.runOnIdle { block = greeting.copy(workItems = greeting.workItems + listOf(
            ActivityItem("Read completed", "Main.kt"), ActivityItem("Files changed", "Main.kt"))) }
        ui.onNodeWithText("Checkpoint saved before edits").assertIsDisplayed()
        ui.onNodeWithText("Activity · 2 steps").performClick()
        ui.onNodeWithText("Files changed · Main.kt").assertIsDisplayed()
        ui.onNodeWithText("test thought", substring = true).assertDoesNotExist()
    }

    @Test fun customGatewayPasteValidatesAndSavesSameBase() {
        var validated: ProviderProfile? = null
        var saved: ProviderProfile? = null
        ui.setContent {
            PocketTheme {
                ProviderSetupScreen(
                    initial = ProviderProfile(ProviderKind.CUSTOM, "", ""), onboarding = true,
                    onDiscover = { _, _ -> error("Explicit model should validate directly") },
                    onValidate = { profile, _, _ -> validated = profile; ConnectionValidation.Success("OK") },
                    onSave = { profile, _ -> saved = profile }, onSelectAgent = {},
                )
            }
        }
        val base = "http://api.mghus.top:8317/v1"
        ui.onNodeWithText("Base URL").performScrollTo().performTextReplacement("$base/chat/completions/")
        ui.onNodeWithText("API key").performScrollTo().performTextReplacement("test-only")
        ui.onNodeWithText("Model name").performScrollTo().performTextReplacement("gpt-6.3-astra")
        ui.onNodeWithText("Continue").performScrollTo().performClick()
        ui.runOnIdle {
            Assert.assertEquals(base, validated?.baseUrl)
            Assert.assertEquals("openai-completions", validated?.dshApi)
            Assert.assertEquals("gpt-6.3-astra", validated?.model)
            Assert.assertEquals(validated, saved)
        }
    }

    @Test @Config(qualifiers = "w390dp-h820dp-notnight-mdpi") fun setup() {
        org.robolectric.shadows.ShadowBuild.setSupportedAbis(arrayOf("arm64-v8a"))
        val originalArch = System.setProperty("os.arch", "aarch64")
        try {
        lateinit var view: android.view.View
        var install = false
        ui.setContent {
            view = LocalView.current
            PocketTheme {
                RuntimeSetupPromptScreen(selectedStacks = emptySet(), selectedAgent = AgentKind.CUSTOM,
                    initialStep = 4, onToggleStack = {}, onDownload = { install = true })
            }
        }
        ui.onNodeWithText("Set up Codizy").assertIsDisplayed()
        ui.onNodeWithText("13 MB").assertIsDisplayed()
        ui.onNodeWithText("82 MB").assertIsDisplayed()
        val image = ui.runOnIdle { view.drawToBitmap() }
        File("build/screens/setup.png").apply { parentFile.mkdirs() }.outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        ui.onNodeWithText("Install Codizy").performClick()
        ui.runOnIdle { Assert.assertTrue(install) }
        } finally {
            System.setProperty("os.arch", originalArch)
        }
    }

    @Test @Config(qualifiers = "w360dp-h800dp-notnight-mdpi") fun phone() = render("phone")
    @Test @Config(qualifiers = "w800dp-h360dp-land-notnight-mdpi") fun landscape() = render("landscape")
    @Test @Config(qualifiers = "w320dp-h640dp-notnight-mdpi") fun cover() = render("cover")
    @Test @Config(qualifiers = "w800dp-h900dp-notnight-mdpi") fun unfolded() = render("unfolded")
    @Test @Config(qualifiers = "w1200dp-h800dp-land-notnight-mdpi") fun tablet() = render("tablet")

    @Test @Config(qualifiers = "w390dp-h820dp-night-mdpi") fun night() = render("night")

    private fun render(name: String) {
        val icons = listOf(Icons.Default.Home, Icons.Default.Folder, Icons.Default.Hub,
            Icons.Default.Settings, Icons.Default.Extension, Icons.Default.Bolt)
        val labels = listOf("Home", "Projects", "Agent", "Settings", "Skills", "Tricks")
        var terminal = false
        val recent = listOf("Weather dashboard", "Notes API", "Portfolio").mapIndexed { index, title ->
            Project(name = title, description = "", language = listOf("Kotlin", "Python", "TypeScript")[index], updatedAtMillis = System.currentTimeMillis() - (index + 1) * 3600000L)
        }
        lateinit var view: android.view.View
        ui.setContent {
            view = LocalView.current
            PocketTheme {
                var selected by remember { mutableIntStateOf(0) }
                var mode by remember { mutableStateOf(ExecutionMode.BUILD) }
                AdaptiveDesk(labels.indices.toList(), selected, labels::get, icons::get, { selected = it }) {
                    if (selected == 0) HomeScreen(
                        runtimeReady = true, allProjects = recent, onModeChange = { mode = it },
                        onProjects = {}, onTerminal = { terminal = true }, onResumeProject = {},
                        executionMode = mode, projectName = "Garden planner", branch = "main",
                        agentKind = AgentKind.CLAUDE_CODE, modelName = "", onOpenDrawer = {},
                        onNewProject = {}, onStartPrompt = {},
                    ) else androidx.compose.material3.Text("Opened ${labels[selected]}")
                }
            }
        }
        ui.onNodeWithText("Garden planner").assertIsDisplayed()
        ui.onNode(hasText("Settings") or hasContentDescription("Settings")).assertIsDisplayed()
        val image = ui.runOnIdle { view.drawToBitmap() }
        File("build/screens/$name.png").apply { parentFile.mkdirs() }.outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        if (name == "landscape") ui.onNodeWithText("Resume").assertIsDisplayed()
        ui.onNodeWithText("Terminal").performScrollTo().performClick()
        ui.runOnIdle { Assert.assertTrue(terminal) }
        ui.onNodeWithText("Review my repo").performScrollTo().performClick()
        ui.onNodeWithText("Review my repository", substring = true).assertExists()
        ui.onNodeWithContentDescription("Find projects").performClick()
        if (name == "phone") {
            val finder = ui.runOnIdle { view.drawToBitmap() }
            File("build/screens/finder.png").outputStream().use { finder.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        ui.onNodeWithText("Find a project").performTextInput("python")
        ui.onNodeWithText("Weather dashboard").assertDoesNotExist()
        ui.onNodeWithContentDescription("Star Notes API").performClick()
        ui.onNodeWithContentDescription("Clear search").performClick()
        ui.onNodeWithText("Starred").performClick()
        ui.onNodeWithText("Notes API").assertIsDisplayed()
        ui.onNodeWithText("Portfolio").assertDoesNotExist()
        ui.onNodeWithContentDescription("Close finder").performClick()
        ui.onNodeWithText("Review my repository", substring = true).assertExists()
        ui.onNodeWithText("Build").performClick()
        ui.onNodeWithText("Plan").performClick()
        ui.onNodeWithText("Plan").assertIsDisplayed()
        ui.onNode(hasText("Agent") or hasContentDescription("Agent")).performClick()
        ui.onNodeWithText("Opened Agent").assertExists()
    }
}
