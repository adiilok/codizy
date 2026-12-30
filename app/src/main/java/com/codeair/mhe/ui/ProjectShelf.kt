package com.codeair.mhe.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codeair.mhe.model.ExecutionMode
import com.codeair.mhe.model.Project

internal enum class ShelfOrder(val label: String) { RECENT("Recent"), NAME("Name"), SAVED("Starred") }

internal fun shelfResults(projects: List<Project>, stars: Set<String>, query: String, order: ShelfOrder): List<Project> {
    val term = query.trim()
    val matches = projects.filter { p ->
        (order != ShelfOrder.SAVED || p.id in stars) && (term.isEmpty() || p.name.contains(term, true) ||
            p.defaultBranch.contains(term, true) || p.language.contains(term, true))
    }
    return if (order == ShelfOrder.NAME) matches.sortedBy { it.name.lowercase() }
    else matches.sortedByDescending { it.updatedAtMillis }
}

@Stable
internal class ProjectStars(private val prefs: android.content.SharedPreferences) {
    var ids by mutableStateOf(prefs.getStringSet("stars", emptySet()).orEmpty().toSet())
        private set
    fun toggle(id: String) {
        ids = if (id in ids) ids - id else ids + id
        prefs.edit().putStringSet("stars", ids).apply()
    }
}

@Composable
internal fun rememberStars(): ProjectStars {
    val context = LocalContext.current
    return remember(context) { ProjectStars(context.getSharedPreferences("project_shelf", 0)) }
}

@Composable
internal fun StarAction(project: Project, stars: ProjectStars) {
    val saved = project.id in stars.ids
    IconButton(onClick = { stars.toggle(project.id) }) {
        Icon(if (saved) Icons.Default.Star else Icons.Outlined.StarBorder,
            if (saved) "Unstar ${project.name}" else "Star ${project.name}", Modifier.size(21.dp),
            if (saved) Color(0xFFE7A42A) else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun ShelfControls(query: String, order: ShelfOrder, changeQuery: (String) -> Unit,
    changeOrder: (ShelfOrder) -> Unit, focus: Boolean = false) {
    val requester = remember { FocusRequester() }
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(value = query, onValueChange = changeQuery, singleLine = true,
        modifier = Modifier.fillMaxWidth().focusRequester(requester), shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = colors.surface, unfocusedBorderColor = colors.outlineVariant),
        placeholder = { Text("Find a project", color = colors.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { changeQuery("") }) { Icon(Icons.Default.Close, "Clear search") } })
    LaunchedEffect(focus) { if (focus) requester.requestFocus() }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ShelfOrder.entries.forEach { option ->
            FilterChip(selected = order == option, onClick = { changeOrder(option) }, label = { Text(option.label) },
                shape = RoundedCornerShape(14.dp), colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.primaryContainer, selectedLabelColor = colors.onPrimaryContainer))
        }
    }
}

@Composable
internal fun ShelfRow(project: Project, stars: ProjectStars, open: (Project) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val accent = listOf(colors.primary, Color(0xFF619BEF), Color(0xFF39BBA7), Color(0xFFE78D6B))[project.name.hashCode() and 3]
    Row(Modifier.fillMaxWidth().clickable { open(project) }.padding(start = 14.dp, end = 4.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Folder, null, Modifier.background(accent.copy(.14f), RoundedCornerShape(12.dp)).padding(10.dp).size(21.dp), accent)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(project.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(project.language, project.defaultBranch, project.formattedUpdatedAt).filter { it.isNotBlank() }.joinToString("  ·  "),
                color = colors.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        StarAction(project, stars)
    }
}

@Composable
internal fun ProjectFinder(projects: List<Project>, stars: ProjectStars, open: (Project) -> Unit, close: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var order by rememberSaveable { mutableStateOf(ShelfOrder.RECENT) }
    val results = remember(projects, query, order, stars.ids) { shelfResults(projects, stars.ids, query, order) }
    androidx.activity.compose.BackHandler(onBack = close)
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Find projects", Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = close) { Icon(Icons.Default.Close, "Close finder") }
            }
            ShelfControls(query, order, { query = it }, { order = it }, true)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (results.isEmpty()) item { Text(if (order == ShelfOrder.SAVED && query.isBlank()) "Star a project to keep it here." else "No matching projects") }
                items(results, key = { it.id }) { project ->
                    Surface(shape = RoundedCornerShape(18.dp)) { ShelfRow(project, stars, open) }
                }
            }
        }
    }
}

@Composable
internal fun ModeSelector(mode: ExecutionMode, select: (ExecutionMode) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)) {
            Text(mode.title, fontSize = 13.sp)
            Icon(Icons.Default.ExpandMore, null, Modifier.size(17.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.widthIn(max = 290.dp)) {
            ExecutionMode.entries.forEach { entry ->
                DropdownMenuItem(text = {
                    Column(Modifier.padding(vertical = 6.dp)) {
                        Text(entry.title, fontWeight = FontWeight.Bold)
                        Text(entry.description, fontSize = 12.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }, onClick = { expanded = false; select(entry) }, trailingIcon = { if (mode == entry) Icon(Icons.Default.Check, null) })
            }
        }
    }
}
