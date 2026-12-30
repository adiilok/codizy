package com.codeair.mhe.ui

import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalView
import androidx.core.view.drawToBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.codeair.mhe.model.AgentKind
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

    @Test @Config(qualifiers = "w360dp-h800dp-night-mdpi") fun phone() = render("phone")
    @Test @Config(qualifiers = "w320dp-h640dp-night-mdpi") fun cover() = render("cover")
    @Test @Config(qualifiers = "w800dp-h900dp-notnight-mdpi") fun unfolded() = render("unfolded")
    @Test @Config(qualifiers = "w1200dp-h800dp-land-night-mdpi") fun tablet() = render("tablet")

    private fun render(name: String) {
        val icons = listOf(Icons.Default.Home, Icons.Default.Folder, Icons.Default.SmartToy,
            Icons.Default.Extension, Icons.Default.Bolt, Icons.Default.Settings)
        val labels = listOf("Home", "Projects", "Agent", "Skills", "Tricks", "Settings")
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
                        allProjects = recent, onModeChange = { mode = it },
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
        ui.onNodeWithText("Terminal").performClick()
        ui.runOnIdle { Assert.assertTrue(terminal) }
        ui.onNodeWithText("Review my repo").performScrollTo().performClick()
        ui.onNodeWithText("Review my repository", substring = true).assertExists()
        ui.onNodeWithContentDescription("Find projects").performClick()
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
