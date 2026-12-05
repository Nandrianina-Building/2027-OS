package com.os2027.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.os2027.app.data.EventEntity
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.JournalEntity
import com.os2027.app.data.L
import com.os2027.app.data.TaskEntity
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppTab
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.Ring
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(vm: AppViewModel, onOpen: (AppPage) -> Unit, onTab: (AppTab) -> Unit) {
    val s by vm.settings.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val events by vm.events.collectAsState()
    val goals by vm.goals.collectAsState()
    val tx by vm.tx.collectAsState()
    val journal by vm.journal.collectAsState()
    val projects by vm.projects.collectAsState()
    val notes by vm.notes.collectAsState()
    val today = D.today()
    val order = s.widgetOrder.split(",").filter { it.isNotBlank() }
    val off = s.widgetOff.split(",").toSet()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "greeting") {
            Greeting(s.name, s.pinHash.isNotEmpty(), { onOpen(AppPage.Search) }, { vm.lock() })
        }
        order.filter { it !in off }.forEach { id ->
            item(key = id) {
                when (id) {
                    "year" -> YearHero(tasks, events, today)
                    "today" -> TodayWidget(vm, tasks, today) { onTab(AppTab.Tasks) }
                    "events" -> EventsWidget(events, today) { onTab(AppTab.Calendar) }
                    "goals" -> GoalsWidget(goals) { onOpen(AppPage.Goals) }
                    "finance" -> FinanceWidget(vm) { onOpen(AppPage.Finance) }
                    "stats" -> StatsWidget(
                        done = tasks.count { it.done },
                        open = tasks.count { !it.done },
                        goalsOn = goals.count { it.status == 0 },
                        goalsDone = goals.count { it.status == 1 },
                        projectsDone = projects.count { it.status == 2 },
                        notes = notes.count { !it.archived }
                    )
                    "journal" -> JournalWidget(journal.firstOrNull { it.day == today }) { onOpen(AppPage.Journal) }
                    "shortcuts" -> Shortcuts(onOpen)
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun Greeting(name: String, hasPin: Boolean, onSearch: () -> Unit, onLock: () -> Unit) {
    val hour = LocalTime.now().hour
    val hello = when {
        hour < 5 -> "Bonne nuit"
        hour < 12 -> "Bonjour"
        hour < 18 -> "Bon après-midi"
        else -> "Bonsoir"
    }
    val today = D.today()
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                if (name.isBlank()) hello else "$hello, $name",
                style = MaterialTheme.typography.headlineMedium,
                color = Os.c.ink
            )
            Text(
                D.longDay(today) + " " + D.date(today).year,
                style = MaterialTheme.typography.bodyMedium,
                color = Os.c.inkSoft
            )
        }
        IconButton(onClick = onSearch) { Icon(Icons.Rounded.Search, "Rechercher", tint = Os.c.ink) }
        if (hasPin) IconButton(onClick = onLock) { Icon(Icons.Rounded.Lock, "Verrouiller", tint = Os.c.ink) }
    }
}

@Composable
private fun YearHero(tasks: List<TaskEntity>, events: List<EventEntity>, today: Long) {
    val now = LocalDate.now()
    val start = LocalDate.of(2027, 1, 1)
    val before = now.isBefore(start)
    val big: String
    val small: String
    val progress: Float
    if (before) {
        val left = ChronoUnit.DAYS.between(now, start)
        big = left.toString()
        small = if (left == 1L) "jour avant 2027" else "jours avant 2027"
        progress = (1f - left / 365f).coerceIn(0f, 1f)
    } else {
        val doy = now.dayOfYear
        val len = now.lengthOfYear()
        big = doy.toString()
        small = "jour sur $len en ${now.year}"
        progress = doy / len.toFloat()
    }
    val dueToday = tasks.count { !it.done && it.dueDay != null && it.dueDay <= today }
    val eventsToday = events.count { it.day == today }
    val summary = buildString {
        append(if (dueToday == 0) "Aucune tâche urgente" else "$dueToday tâche${if (dueToday > 1) "s" else ""} à traiter")
        append(" · ")
        append(if (eventsToday == 0) "aucun événement" else "$eventsToday événement${if (eventsToday > 1) "s" else ""}")
    }
    OsCard(container = Os.c.accent, border = false) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(big, style = MaterialTheme.typography.displayLarge, color = Os.c.onAccent)
                Text(small, style = MaterialTheme.typography.titleMedium, color = Os.c.onAccent.copy(alpha = 0.85f))
            }
            Ring(
                progress = progress, diameter = 96.dp, stroke = 9.dp,
                track = Os.c.onAccent.copy(alpha = 0.22f), color = Os.c.onAccent
            ) {
                Text(
                    "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = Os.c.onAccent
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(summary, style = MaterialTheme.typography.bodyMedium, color = Os.c.onAccent.copy(alpha = 0.9f))
    }
}

@Composable
private fun WidgetCard(title: String, action: String?, onAction: () -> Unit, content: @Composable () -> Unit) {
    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Os.c.ink, modifier = Modifier.weight(1f))
            if (action != null) {
                Text(
                    action,
                    style = MaterialTheme.typography.labelLarge,
                    color = Os.c.accent,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(6.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun TodayWidget(vm: AppViewModel, tasks: List<TaskEntity>, today: Long, onAll: () -> Unit) {
    val due = tasks
        .filter { !it.done && it.dueDay != null && it.dueDay <= today }
        .sortedWith(compareBy<TaskEntity>({ it.dueDay ?: 0L }, { -it.priority }))
    val fmt = LocalDateFmt.current
    WidgetCard("Aujourd'hui", if (due.size > 5) "Tout voir" else "Tâches", onAll) {
        if (due.isEmpty()) {
            Text(
                "Rien d'urgent. Ajoutez une tâche avec une échéance pour la voir ici.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                due.take(5).forEach { t ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        com.os2027.app.ui.components.CheckDot(false) { vm.toggleTask(t) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 2)
                            val late = t.dueDay != null && t.dueDay < today
                            if (late) {
                                Text(
                                    "En retard · " + D.rel(t.dueDay, fmt),
                                    style = MaterialTheme.typography.bodySmall, color = Os.c.bad
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsWidget(events: List<EventEntity>, today: Long, onAll: () -> Unit) {
    val upcoming = events.filter { it.day != null && it.day >= today && it.day <= today + 30 }.take(4)
    val undated = events.count { it.day == null }
    WidgetCard("À venir", "Agenda", onAll) {
        if (upcoming.isEmpty()) {
            Text(
                "Aucun événement dans les 30 prochains jours.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                upcoming.forEach { e ->
                    val day = e.day ?: today
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.width(48.dp).clip(RoundedCornerShape(12.dp)).background(Os.c.surfaceHigh).padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(D.dayOfMonth(day).toString(), style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                            Text(D.monthShort(day), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                            val meta = listOfNotNull(
                                e.startMin?.let { D.minutesToText(it) },
                                e.location.ifBlank { null },
                                if (e.planned) "prévisionnel" else null
                            ).joinToString(" · ")
                            if (meta.isNotEmpty()) {
                                Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                            }
                        }
                    }
                }
            }
        }
        if (undated > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                "$undated événement${if (undated > 1) "s" else ""} sans date à planifier",
                style = MaterialTheme.typography.bodySmall, color = Os.c.warn
            )
        }
    }
}

@Composable
private fun GoalsWidget(goals: List<GoalEntity>, onAll: () -> Unit) {
    val active = goals.filter { it.status == 0 }.take(3)
    WidgetCard("Objectifs en cours", "Tous", onAll) {
        if (active.isEmpty()) {
            Text(
                "Aucun objectif en cours. Fixez-en un pour suivre votre progression.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                active.forEach { g ->
                    Column {
                        Row {
                            Text(g.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                            Text("${g.progress}%", style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.height(6.dp))
                        ProgressBar(g.progress / 100f)
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceWidget(vm: AppViewModel, onOpen: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val ym = YearMonth.now()
    val month = tx.filter { YearMonth.from(D.date(it.day)) == ym }
    val income = month.filter { it.type == 1 }.sumOf { it.amountCents }
    val expense = month.filter { it.type == 0 }.sumOf { it.amountCents }
    WidgetCard("Finances du mois", "Détails", onOpen) {
        if (month.isEmpty()) {
            Text(
                "Aucune transaction ce mois-ci.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Row(Modifier.fillMaxWidth()) {
                MoneyCell("Revenus", money(income), Os.c.good, Modifier.weight(1f))
                MoneyCell("Dépenses", money(expense), Os.c.bad, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Solde du mois : " + (if (income - expense < 0) "−" else "") + money(kotlin.math.abs(income - expense)),
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        }
    }
}

@Composable
private fun MoneyCell(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, maxLines = 1)
    }
}

@Composable
private fun StatsWidget(done: Int, open: Int, goalsOn: Int, goalsDone: Int, projectsDone: Int, notes: Int) {
    WidgetCard("Chiffres clés", null, {}) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth()) {
                StatCell(done, "tâches faites", Modifier.weight(1f))
                StatCell(open, "tâches restantes", Modifier.weight(1f))
                StatCell(notes, "notes", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth()) {
                StatCell(goalsOn, "objectifs en cours", Modifier.weight(1f))
                StatCell(goalsDone, "objectifs atteints", Modifier.weight(1f))
                StatCell(projectsDone, "projets terminés", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatCell(value: Int, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
    }
}

@Composable
private fun JournalWidget(entry: JournalEntity?, onOpen: () -> Unit) {
    WidgetCard("Journal du jour", if (entry == null) "Écrire" else "Ouvrir", onOpen) {
        if (entry == null) {
            Text(
                "Pas encore d'entrée aujourd'hui. Notez votre humeur et ce qui compte.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Row(verticalAlignment = Alignment.Top) {
                Text(L.MOODS[entry.mood.coerceIn(0, 4)], style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Text(
                    entry.content.ifBlank { L.MOOD_NAMES[entry.mood.coerceIn(0, 4)] },
                    style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, maxLines = 3
                )
            }
        }
    }
}

@Composable
private fun Shortcuts(onOpen: (AppPage) -> Unit) {
    ChipRow {
        Chip("Objectifs", false, { onOpen(AppPage.Goals) })
        Chip("Projets", false, { onOpen(AppPage.Projects) })
        Chip("Journal", false, { onOpen(AppPage.Journal) })
        Chip("Notes", false, { onOpen(AppPage.Notes) })
        Chip("Finances", false, { onOpen(AppPage.Finance) })
        Chip("Documents", false, { onOpen(AppPage.Documents) })
    }
}
