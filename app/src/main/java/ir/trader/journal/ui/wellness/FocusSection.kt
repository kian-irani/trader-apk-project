package ir.trader.journal.ui.wellness

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.currentLocaleTag
import ir.trader.journal.ui.util.rememberDateFormatterResources
import java.time.ZoneId

@Composable
internal fun FocusSection(
    sessions: List<FocusSession>,
    zone: ZoneId,
    onSave: (FocusSession) -> Unit,
    onDelete: (String) -> Unit,
) {
    val focusSubjectRequired = stringResource(R.string.focus_subject_required)
    val dateFormatterResources = rememberDateFormatterResources()
    val localeTag = currentLocaleTag()

    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val active = sessions.firstOrNull { it.endedAtEpochMillis == null }

    Text(stringResource(R.string.wellness_tab_focus), style = MaterialTheme.typography.titleLarge)
    if (active == null) {
        if (sessions.isEmpty()) TraderEmptyState(
            stringResource(R.string.focus_empty_title),
            stringResource(R.string.focus_empty_description),
            Modifier.testTag("focus_empty"),
        )
        Button(onClick = { showEditor = true }, modifier = Modifier.fillMaxWidth().testTag("focus_start")) {
            Text(stringResource(R.string.focus_start_session))
        }
    } else {
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text(active.subject, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.wellness_started_at, DateFormatter.dateTime(active.startedAtEpochMillis, zone.id, localeTag)))
                Text(stringResource(R.string.focus_interruptions, formatReportNumber(active.interruptionCount, localeTag)))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(onClick = { onSave(active.copy(interruptionCount = active.interruptionCount + 1)) }) { Text(stringResource(R.string.focus_record_interruption)) }
                    Button(onClick = { onSave(active.copy(endedAtEpochMillis = System.currentTimeMillis())) }, modifier = Modifier.testTag("focus_finish")) {
                        Text(stringResource(R.string.common_finish))
                    }
                }
                TextButton(onClick = { pendingDeleteId = active.id }, modifier = Modifier.testTag("focus_delete_session")) {
                    Text(stringResource(R.string.focus_delete_active_session))
                }
            }
        }
    }
    sessions.filter { it.endedAtEpochMillis != null }.forEach { session ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(session.subject, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.focus_session_summary, DateFormatter.durationMinutes(session.durationMinutes ?: 0, dateFormatterResources), formatReportNumber(session.interruptionCount, localeTag)))
                session.goal?.let { Text(it) }
                TextButton(onClick = { pendingDeleteId = session.id }, modifier = Modifier.testTag("focus_delete_session")) {
                    Text(stringResource(R.string.focus_delete_session_action))
                }
            }
        }
    }
    if (pendingDeleteId != null) {
        val id = pendingDeleteId!!
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(stringResource(R.string.focus_delete_title)) },
            text = { Text(stringResource(R.string.focus_delete_confirmation)) },
            confirmButton = {
                Button(onClick = { onDelete(id); pendingDeleteId = null }, modifier = Modifier.testTag("focus_confirm_delete")) { Text(stringResource(R.string.common_delete)) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteId = null }, modifier = Modifier.testTag("focus_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(R.string.focus_new_session_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(subject, { subject = it; error = null }, label = { Text(stringResource(R.string.focus_subject_label)) }, modifier = Modifier.fillMaxWidth().testTag("focus_subject"))
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedTextField(goal, { goal = it }, label = { Text(stringResource(R.string.focus_goal_label)) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (subject.isBlank()) {
                        error = focusSubjectRequired
                    } else {
                        onSave(FocusSession(subject = subject.trim(), goal = goal.trim().ifBlank { null }, startedAtEpochMillis = System.currentTimeMillis()))
                        subject = ""
                        goal = ""
                        error = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("focus_save")) { Text(stringResource(R.string.common_start)) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
