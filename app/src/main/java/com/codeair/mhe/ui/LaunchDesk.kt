package com.codeair.mhe.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DeskLogo() {
    Icon(androidx.compose.ui.res.painterResource(com.codeair.mhe.R.drawable.codizy_logo), null,
        Modifier.size(34.dp), tint = Color.Unspecified)
}

@Composable
internal fun RuntimeStrip(ready: Boolean, terminal: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = terminal, shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, colors.outlineVariant)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(8.dp).background(if (!ready) colors.onSurfaceVariant else if (colors.surface.luminance() > .5f)
                com.codeair.mhe.ui.theme.CalmColors.Done else com.codeair.mhe.ui.theme.CalmColors.TerminalGreen, CircleShape))
            Column(Modifier.weight(1f)) {
                Text(if (ready) "${com.codeair.mhe.runtime.RuntimeInstaller.GUEST_OS_LABEL} ready" else "Local runtime", style = MaterialTheme.typography.titleSmall)
                Text("PRoot · ARM64", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            Icon(Icons.Default.Terminal, null, Modifier.size(18.dp))
            Text("Terminal", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
internal fun LaunchDesk(projectName: String?, branch: String?, onResume: () -> Unit, onProjects: () -> Unit,
    onQuick: () -> Unit, onNew: () -> Unit, compact: Boolean, runtime: @Composable () -> Unit, suggest: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 640.dp
        val narrow = maxWidth < 320.dp
        val launch: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, colors.outlineVariant)) {
                    if (compact && !narrow) Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(projectName ?: "Quick Project", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (projectName != null && !branch.isNullOrBlank()) Text(branch, color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(onClick = if (projectName == null) onQuick else onResume, modifier = Modifier.heightIn(min = 48.dp), shape = MaterialTheme.shapes.small) {
                            Text(if (projectName == null) "Start" else "Resume")
                        }
                    } else Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (projectName == null) "GET STARTED" else "CONTINUE SESSION", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text(projectName ?: "Quick Project", style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (projectName == null) Text("Start now, name it later.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        else if (!branch.isNullOrBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountTree, null, Modifier.size(15.dp), colors.onSurfaceVariant)
                            Text(branch, Modifier.padding(start = 6.dp), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(onClick = if (projectName == null) onQuick else onResume,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = MaterialTheme.shapes.small,
                            colors = if (projectName == null) ButtonDefaults.buttonColors(containerColor = colors.secondary, contentColor = colors.onSecondary) else ButtonDefaults.buttonColors()) {
                            Text(if (projectName == null) "Start quick project" else "Resume")
                            Icon(Icons.Default.ArrowForward, null, Modifier.padding(start = 8.dp).size(17.dp))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onProjects) { Text("Projects", color = colors.onSurface) }
                    TextButton(onClick = onNew) { Text("+ New project", color = colors.onSurface) }
                }
                if (compact) runtime()
            }
        }
        val ideas: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Quick prompts", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                val prompts = listOf(
                            Triple(Icons.Default.Web, "Build a landing page", "Build a responsive landing page with a hero, features and contact form."),
                            Triple(Icons.Default.BugReport, "Fix a failing workflow", "Find the failing workflow, explain the cause and fix it. Run the relevant checks."),
                            Triple(Icons.Default.Code, "Review my repo", "Review my repository and list the most important improvements with file paths."),
                            Triple(Icons.Default.Terminal, "Run a terminal task", "Check the available build commands and run the project tests in the terminal.")
                )
                if (!wide) {
                    prompts.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { (icon, label, text) ->
                                Surface(onClick = { suggest(text) }, modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, colors.outlineVariant)) {
                                    Row(Modifier.heightIn(min = 56.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(icon, null, Modifier.size(18.dp), colors.onSurfaceVariant)
                                        Text(label, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                } else Surface(shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, colors.outlineVariant)) {
                    Column {
                        prompts.forEachIndexed { index, (icon, label, text) ->
                            if (index > 0) HorizontalDivider(Modifier.padding(start = 50.dp), color = colors.outlineVariant)
                            Row(Modifier.fillMaxWidth().clickable { suggest(text) }.heightIn(min = 58.dp)
                                .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, null, Modifier.size(19.dp), colors.onSurfaceVariant)
                                Text(label, Modifier.weight(1f).padding(horizontal = 14.dp), fontSize = 15.sp)
                                Icon(Icons.Default.NorthWest, null, Modifier.size(16.dp), colors.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        if (wide) Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(Modifier.weight(1.1f)) { launch() }; Box(Modifier.weight(1f)) { ideas() }
        } else Column(verticalArrangement = Arrangement.spacedBy(if (narrow) 8.dp else 12.dp)) { launch(); ideas() }
    }
}
