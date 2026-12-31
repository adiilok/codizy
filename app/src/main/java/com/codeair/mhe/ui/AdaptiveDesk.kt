package com.codeair.mhe.ui

import android.app.Activity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

@Composable
internal fun FoldSafeWindow(activity: Activity, content: @Composable () -> Unit) {
    val layout by remember(activity) { WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity) }
        .collectAsStateWithLifecycle(null)
    val hinge = layout?.displayFeatures?.filterIsInstance<FoldingFeature>()?.firstOrNull { it.isSeparating }
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val vertical = hinge?.orientation == FoldingFeature.Orientation.VERTICAL
        val bounds = hinge?.bounds
        val gap = if (bounds == null) 0 else if (vertical)
            panelInset(constraints.maxWidth, bounds.left, bounds.right)
        else panelInset(constraints.maxHeight, bounds.top, bounds.bottom)
        with(LocalDensity.current) {
            Box(Modifier.fillMaxSize().absolutePadding(
                left = if (vertical && gap < 0) (-gap).toDp() else 0.dp,
                right = if (vertical && gap > 0) gap.toDp() else 0.dp,
                top = if (!vertical && gap < 0) (-gap).toDp() else 0.dp,
                bottom = if (!vertical && gap > 0) gap.toDp() else 0.dp,
            ).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) { content() }
        }
    }
}

// A separating hinge can leave a short pane inside a tall Android window.
internal val LocalCompactDesk = compositionLocalOf<Boolean?> { null }

@Composable
internal fun <T> AdaptiveDesk(
    destinations: List<T>, selected: T, title: (T) -> String, icon: (T) -> ImageVector,
    select: (T) -> Unit, extra: @Composable ColumnScope.() -> Unit = {}, content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val mode = deskMode(maxWidth.value, maxHeight.value, WindowInsets.ime.getBottom(LocalDensity.current) > 0)
        val available = maxWidth
        val compactHeight = maxHeight < 440.dp
        val expanded = mode == DeskMode.SIDEBAR
        Row(Modifier.fillMaxSize()) {
            if (expanded || mode == DeskMode.RAIL) {
                val shortRail = !expanded && compactHeight
                Column(Modifier.width(if (expanded) 216.dp else if (shortRail) 60.dp else 86.dp).fillMaxHeight()
                    .background(colors.surface).systemBarsPadding().verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = if (shortRail) 2.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(if (shortRail) 0.dp else 4.dp)) {
                    if (expanded) Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        DeskLogo()
                        Text("Codizy", Modifier.padding(start = 10.dp), color = colors.onSurface,
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    destinations.forEach { item ->
                        DockItem(title(item), icon(item), item == selected, expanded, Modifier.fillMaxWidth(), shortRail) { select(item) }
                    }
                    if (expanded) extra()
                }
                VerticalDivider(color = colors.outlineVariant)
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    CompositionLocalProvider(LocalCompactDesk provides compactHeight, content = content)
                }
                if (mode == DeskMode.DOCK) {
                    HorizontalDivider(color = colors.outlineVariant)
                    val overflow = if (destinations.size > 5) destinations.drop(4) else emptyList()
                    val direct = if (overflow.isEmpty()) destinations else destinations.take(4)
                    val compact = available < 310.dp || LocalDensity.current.fontScale > 1.15f
                    Row(Modifier.fillMaxWidth().background(colors.surface).navigationBarsPadding()) {
                        direct.forEach { item ->
                            DockItem(title(item), icon(item), item == selected, false, Modifier.weight(1f), compact) { select(item) }
                        }
                        if (overflow.isNotEmpty()) {
                            var open by remember { mutableStateOf(false) }
                            Box(Modifier.weight(1f)) {
                                DockItem("More", Icons.Default.MoreHoriz, selected in overflow, false, Modifier.fillMaxWidth(), compact) { open = true }
                                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                                    overflow.forEach { item ->
                                        DropdownMenuItem(text = { Text(title(item)) }, leadingIcon = { Icon(icon(item), null) },
                                            onClick = { open = false; select(item) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockItem(label: String, icon: ImageVector, active: Boolean, expanded: Boolean, modifier: Modifier, compact: Boolean = false, click: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tint by androidx.compose.animation.animateColorAsState(if (active) com.codeair.mhe.ui.theme.CalmColors.Accent else colors.onSurfaceVariant, label = "navigation tint")
    val item = modifier.heightIn(min = if (compact) 48.dp else 50.dp).background(if (active && expanded) colors.primaryContainer else colors.surface, RoundedCornerShape(16.dp))
        .selectable(active, role = Role.Tab, onClick = click).padding(vertical = 5.dp)
    if (expanded) {
        Row(item.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, null, Modifier.size(21.dp), tint)
            Text(label, color = if (active) colors.onSurface else colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        Column(item, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, if (compact) label else null, Modifier.size(if (compact) 23.dp else 20.dp), tint)
            if (!compact) Text(label, color = if (active) colors.onSurface else colors.onSurfaceVariant, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
