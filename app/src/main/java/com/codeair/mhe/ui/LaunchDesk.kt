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
    Box(Modifier.size(34.dp).background(Brush.linearGradient(listOf(Color(0xFFB8ACFF), Color(0xFF6857F7))), RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center) { Icon(Icons.Default.Code, null, Modifier.size(24.dp), Color.White) }
}

@Composable
internal fun LaunchDesk(projectName: String?, branch: String?, onResume: () -> Unit, onProjects: () -> Unit,
    onTerminal: () -> Unit, onNew: () -> Unit, suggest: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 640.dp
        val narrow = maxWidth < 320.dp
        val launch: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(onClick = if (projectName == null) onNew else onResume, shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF302969), contentColor = Color.White) {
                    Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF252050), Color(0xFF5141B3), Color(0xFF7865EB))))) {
                        Canvas(Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            val r = minOf(w * .155f, h * .39f)
                            val x = w - r * 1.31f
                            val y = h * .39f
                            val step = 14.dp.toPx()
                            for (i in 0..(w*.48f/step).toInt()) for (j in 0..(h/step).toInt())
                                drawCircle(Color.White.copy(.18f), 1.dp.toPx(), Offset(w-i*step-5, j*step+5))
                            for (i in 2 downTo 0) {
                                val cy = y + i*r*.36f
                                val tile = Path().apply {
                                    moveTo(x-r,cy); lineTo(x,cy-r*.54f); lineTo(x+r,cy); lineTo(x,cy+r*.54f); close()
                                }
                                val shades = when(i) {
                                    0 -> listOf(Color(0xFFF7F5FF),Color(0xFFBFB9FF))
                                    1 -> listOf(Color(0xFFB393FF),Color(0xFF7A62FF))
                                    else -> listOf(Color(0xFF7F9EFF),Color(0xFF382591))
                                }
                                drawPath(tile, Brush.linearGradient(shades, Offset(x-r,cy), Offset(x+r,cy)))
                                drawPath(tile, Color.White.copy(.6f), style = Stroke(1.dp.toPx(), join = StrokeJoin.Round))
                            }
                            for (sign in listOf(-1,1)) for (dy in listOf(-1,1))
                                drawLine(Color(0xFF5544C4), Offset(x+sign*r*.41f,y), Offset(x+sign*r*.21f,y+dy*r*.14f), r*.065f, StrokeCap.Round)
                            drawLine(Color(0xFF5544C4), Offset(x-r*.08f,y+r*.16f),Offset(x+r*.08f,y-r*.16f),r*.06f,StrokeCap.Round)
                        }
                        Column(Modifier.fillMaxWidth(.62f).padding(start = 18.dp, top = if (narrow) 12.dp else 20.dp, bottom = if (narrow) 12.dp else 18.dp)) {
                            Text(if (projectName == null) "GET STARTED" else "CONTINUE", fontSize = 11.sp, letterSpacing = 1.6.sp,
                                color = Color(0xFFD5CFFF), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(7.dp))
                            Text(projectName ?: "New project", fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = (-.5).sp,
                                fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (projectName != null && !branch.isNullOrBlank()) Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountTree, null, Modifier.size(14.dp)); Spacer(Modifier.width(6.dp))
                                Text(branch, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.height(if (narrow) 6.dp else 16.dp))
                            Row(Modifier.background(Color.White, CircleShape).padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(if (projectName == null) "Create" else "Open project", color = Color(0xFF302569), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp)); Icon(Icons.Default.ArrowOutward, null, Modifier.size(15.dp), Color(0xFF302569))
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LaunchAction("Projects", Icons.Default.Folder, Color(0xFF719BFF), onProjects)
                    LaunchAction("Terminal", Icons.Default.Terminal, Color(0xFF40CAB1), onTerminal)
                    LaunchAction("New", Icons.Default.Add, Color(0xFFAC8AFF), onNew)
                }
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
                                        Icon(icon, null, Modifier.size(18.dp), colors.primary)
                                        Text(label, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                } else Surface(shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, colors.outlineVariant)) {
                    Column {
                        prompts.forEachIndexed { index, (icon, label, text) ->
                            if (index > 0) HorizontalDivider(Modifier.padding(start = 50.dp), color = colors.outlineVariant)
                            Row(Modifier.fillMaxWidth().clickable { suggest(text) }.heightIn(min = 58.dp)
                                .padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, null, Modifier.size(19.dp), colors.primary)
                                Text(label, Modifier.weight(1f).padding(horizontal = 14.dp), fontSize = 14.sp)
                                Icon(Icons.Default.NorthWest, null, Modifier.size(16.dp), colors.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        if (wide) Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(Modifier.weight(1.1f)) { launch() }; Box(Modifier.weight(1f)) { ideas() }
        } else Column(verticalArrangement = Arrangement.spacedBy(if (narrow) 12.dp else 20.dp)) { launch(); ideas() }
    }
}

@Composable
private fun RowScope.LaunchAction(label: String, icon: ImageVector, accent: Color, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = click, modifier = Modifier.weight(1f), shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.outlineVariant)) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, Modifier.background(accent.copy(.15f), RoundedCornerShape(11.dp)).padding(7.dp).size(20.dp),
                if (colors.surface.luminance() > .5f) lerp(accent, Color.Black, .4f) else accent)
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}
