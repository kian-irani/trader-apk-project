package ir.trader.journal.ui.trading

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.trading.TradeExportFormat
import ir.trader.journal.domain.trading.TradeExportFormatter
import ir.trader.journal.domain.trading.TradeFilterEngine
import ir.trader.journal.domain.sessions.MarketSessionClock
import ir.trader.journal.ui.planner.JalaliDatePickerDialog
import ir.trader.journal.ui.util.DateFormatter
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalChangePreviewBuilder
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.filterMt5CloseCandidates
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeMistakeTag
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradeSetupRule
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.trading.TradeChecklist
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeSetupAnalytics
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Instant
import java.util.Currency
import java.util.Locale


@Composable
internal fun TradeEditorDialog(
    initial: TradeRecord?,
    defaultSymbol: String,
    setups: List<TradeSetup>,
    onDismiss: () -> Unit,
    onSave: (TradeRecord) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial?.symbol ?: defaultSymbol) }
    var direction by remember(initial) { mutableStateOf(initial?.direction ?: TradeDirection.BUY) }
    var entry by remember(initial) { mutableStateOf(initial?.entryPrice?.toString().orEmpty()) }
    var stop by remember(initial) { mutableStateOf(initial?.stopLoss?.toString().orEmpty()) }
    var target by remember(initial) { mutableStateOf(initial?.takeProfit?.toString().orEmpty()) }
    var exit by remember(initial) { mutableStateOf(initial?.exitPrice?.toString().orEmpty()) }
    var volume by remember(initial) { mutableStateOf(initial?.volume?.toString().orEmpty()) }
    var pnl by remember(initial) { mutableStateOf(initial?.profitLoss?.toString().orEmpty()) }
    var accountAlias by remember(initial) { mutableStateOf(initial?.accountAlias.orEmpty()) }
    var profitCurrencyCode by remember(initial) { mutableStateOf(initial?.profitCurrencyCode.orEmpty()) }
    val decoded = remember(initial) { TradeNotesCodec.decode(initial?.notes) }
    var notes by remember(initial) { mutableStateOf(decoded.first) }
    var checklist by remember(initial) { mutableStateOf(decoded.second) }
    var selectedSetupId by remember(initial) { mutableStateOf(initial?.setupId?.takeIf { id -> setups.any { it.id == id } }) }
    var setupChecklist by remember(initial) { mutableStateOf(initial?.setupChecklist.orEmpty()) }
    var emotionBefore by remember(initial) { mutableStateOf(initial?.emotionBefore) }
    var emotionAfter by remember(initial) { mutableStateOf(initial?.emotionAfter) }
    var selectedMistakeTags by remember(initial) { mutableStateOf(initial?.mistakeTags?.toSet().orEmpty()) }
    var planAdherence by remember(initial) { mutableStateOf(initial?.planAdherence) }
    val selectedSetup = setups.firstOrNull { it.id == selectedSetupId }
    val selectableSetups = setups.filter { !it.isArchived || it.id == initial?.setupId }
    var error by remember { mutableStateOf<String?>(null) }
    val buyStopLossError = stringResource(R.string.trade_validation_buy_stop_loss)
    val buyTakeProfitError = stringResource(R.string.trade_validation_buy_take_profit)
    val sellStopLossError = stringResource(R.string.trade_validation_sell_stop_loss)
    val sellTakeProfitError = stringResource(R.string.trade_validation_sell_take_profit)
    val genericTradeValidationError = stringResource(R.string.trade_validation_generic)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "ثبت معامله" else "ویرایش معامله") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(symbol, { symbol = it.uppercase().filter { c -> c.isLetterOrDigit() || c in "._-" }.take(16) },
                    label = { Text("نماد") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("trade_symbol"))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = direction == TradeDirection.BUY, onClick = { direction = TradeDirection.BUY }, label = { Text("خرید") }, modifier = Modifier.testTag("trade_direction_buy"))
                    FilterChip(selected = direction == TradeDirection.SELL, onClick = { direction = TradeDirection.SELL }, label = { Text("فروش") }, modifier = Modifier.testTag("trade_direction_sell"))
                }
                OutlinedTextField(entry, { entry = it }, label = { Text("قیمت ورود") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_entry_price"))
                OutlinedTextField(stop, { stop = it }, label = { Text("حد ضرر (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_stop_loss"))
                OutlinedTextField(target, { target = it }, label = { Text("حد سود (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_take_profit"))
                OutlinedTextField(exit, { exit = it }, label = { Text("قیمت خروج؛ خالی = باز") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(volume, { volume = it }, label = { Text("حجم (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pnl, { pnl = it }, label = { Text("سود/زیان پولی (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_profit_loss"))
                OutlinedTextField(
                    accountAlias,
                    { accountAlias = it.take(64) },
                    label = { Text("نام حساب (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("trade_account_alias"),
                )
                OutlinedTextField(
                    profitCurrencyCode,
                    { profitCurrencyCode = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) },
                    label = { Text("ارز سود/زیان (کد ISO 4217)") },
                    supportingText = { Text("مثال: USD یا EUR؛ خالی یعنی ارز نامشخص") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_profit_currency"),
                )

                Text(stringResource(R.string.trade_setup_select_title), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = selectedSetupId == null,
                        onClick = { selectedSetupId = null; setupChecklist = emptyMap() },
                        label = { Text(stringResource(R.string.trade_setup_none)) },
                        modifier = Modifier.testTag("trade_setup_select_none"),
                    )
                    selectableSetups.forEach { setup ->
                        FilterChip(
                            selected = selectedSetupId == setup.id,
                            onClick = {
                                selectedSetupId = setup.id
                                setupChecklist = setup.rules.associate { rule ->
                                    rule.id to (setupChecklist[rule.id] ?: false)
                                }
                            },
                            label = { Text(setup.name) },
                            modifier = Modifier.testTag("trade_setup_select_${setup.id}"),
                        )
                    }
                }
                if (selectedSetup != null) {
                    Text(stringResource(R.string.trade_setup_rules_title), style = MaterialTheme.typography.labelLarge)
                    selectedSetup.rules.forEach { rule ->
                        ChecklistRow(
                            rule.title,
                            setupChecklist[rule.id] == true,
                            Modifier.testTag("trade_setup_rule_${rule.id}"),
                        ) { checked ->
                            setupChecklist = setupChecklist + (rule.id to checked)
                        }
                    }
                    if (selectedSetup.rules.isNotEmpty() && selectedSetup.rules.any { setupChecklist[it.id] != true }) {
                        Text(
                            stringResource(R.string.trade_setup_checklist_incomplete),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("trade_setup_soft_warning"),
                        )
                    }
                }
                EmotionRatingRow(
                    title = stringResource(R.string.trade_emotion_before),
                    selected = emotionBefore,
                    testTag = "trade_emotion_before",
                    onSelected = { emotionBefore = it },
                )
                EmotionRatingRow(
                    title = stringResource(R.string.trade_emotion_after),
                    selected = emotionAfter,
                    testTag = "trade_emotion_after",
                    onSelected = { emotionAfter = it },
                )
                Text(stringResource(R.string.trade_plan_adherence_title), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = planAdherence == null,
                        onClick = { planAdherence = null },
                        label = { Text(stringResource(R.string.trade_optional_not_set)) },
                        modifier = Modifier.testTag("trade_plan_adherence_unknown"),
                    )
                    FilterChip(
                        selected = planAdherence == true,
                        onClick = { planAdherence = true },
                        label = { Text(stringResource(R.string.trade_plan_followed)) },
                        modifier = Modifier.testTag("trade_plan_adherence_yes"),
                    )
                    FilterChip(
                        selected = planAdherence == false,
                        onClick = { planAdherence = false },
                        label = { Text(stringResource(R.string.trade_plan_not_followed)) },
                        modifier = Modifier.testTag("trade_plan_adherence_no"),
                    )
                }
                Text(stringResource(R.string.trade_mistake_tags_title), style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    TradeMistakeTag.entries.chunked(2).forEach { rowTags ->
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            rowTags.forEach { tag ->
                                FilterChip(
                                    selected = tag.name in selectedMistakeTags,
                                    onClick = {
                                        selectedMistakeTags = if (tag.name in selectedMistakeTags) {
                                            selectedMistakeTags - tag.name
                                        } else {
                                            selectedMistakeTags + tag.name
                                        }
                                    },
                                    label = { Text(stringResource(mistakeTagResource(tag.name))) },
                                    modifier = Modifier.testTag("trade_mistake_${tag.name}"),
                                )
                            }
                        }
                    }
                }
                Text("چک‌لیست پیش از ورود", style = MaterialTheme.typography.titleSmall)
                ChecklistRow("زمان مجاز سشن", checklist.sessionTime) { checklist = checklist.copy(sessionTime = it) }
                ChecklistRow("سطح کلیدی", checklist.keyLevel) { checklist = checklist.copy(keyLevel = it) }
                ChecklistRow("ساختار بازار", checklist.marketStructure) { checklist = checklist.copy(marketStructure = it) }
                ChecklistRow("تریگر ورود", checklist.trigger) { checklist = checklist.copy(trigger = it) }
                ChecklistRow("حد ضرر مشخص", checklist.stopLoss) { checklist = checklist.copy(stopLoss = it) }
                ChecklistRow("هدف/نسبت سود به ریسک", checklist.takeProfit) { checklist = checklist.copy(takeProfit = it) }
                OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت و دلیل معامله") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = entry.toDoubleOrNull()
                val sl = stop.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val tp = target.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val ex = exit.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val vol = volume.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val result = pnl.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                try {
                    require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { "نماد معتبر نیست." }
                    require(e != null && e.isFinite() && e > 0.0) { "قیمت ورود معتبر نیست." }
                    require(stop.isBlank() || (sl != null && sl.isFinite() && sl > 0.0)) { "حد ضرر معتبر نیست." }
                    require(target.isBlank() || (tp != null && tp.isFinite() && tp > 0.0)) { "حد سود معتبر نیست." }
                    require(exit.isBlank() || (ex != null && ex.isFinite() && ex > 0.0)) { "قیمت خروج معتبر نیست." }
                    require(volume.isBlank() || (vol != null && vol.isFinite() && vol > 0.0)) { "حجم معتبر نیست." }
                    require(pnl.isBlank() || (result != null && result.isFinite() && ex != null)) { "برای ثبت سود/زیان، قیمت خروج را هم وارد کنید." }
                    val normalizedAlias = accountAlias.trim().replace(Regex("\\s+"), " ").takeIf(String::isNotBlank)
                    val normalizedCurrency = profitCurrencyCode.trim().uppercase(Locale.ROOT).takeIf(String::isNotBlank)
                    require(normalizedAlias == null || normalizedAlias.length <= 64) { "نام حساب بیش از حد طولانی است." }
                    require(normalizedCurrency == null || runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess) {
                        "کد ارز معتبر ISO 4217 وارد کنید."
                    }
                    val opened = initial?.openedAtEpochMillis ?: System.currentTimeMillis()
                    val encodedNotes = TradeNotesCodec.encode(notes, checklist)
                    onSave(TradeRecord(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        symbol = symbol, direction = direction, entryPrice = e!!, stopLoss = sl, takeProfit = tp,
                        exitPrice = ex, volume = vol, openedAtEpochMillis = opened,
                        closedAtEpochMillis = if (ex == null) null else maxOf(initial?.closedAtEpochMillis ?: System.currentTimeMillis(), opened),
                        profitLoss = result, notes = encodedNotes,
                        accountAlias = normalizedAlias, profitCurrencyCode = normalizedCurrency,
                        mt5AccountTicket = initial?.mt5AccountTicket,
                        setupId = selectedSetupId,
                        setupRuleTitles = selectedSetup?.rules?.associate { it.id to it.title }.orEmpty(),
                        setupChecklist = setupChecklist,
                        emotionBefore = emotionBefore,
                        emotionAfter = emotionAfter,
                        mistakeTags = selectedMistakeTags.toList().sorted(),
                        planAdherence = planAdherence,
                        createdAtEpochMillis = initial?.createdAtEpochMillis ?: System.currentTimeMillis(),
                        updatedAtEpochMillis = System.currentTimeMillis(),
                    ))
                } catch (failure: IllegalArgumentException) {
                    error = when (failure.message) {
                        "Buy stop loss must be below entry price" -> buyStopLossError
                        "Buy take profit must be above entry price" -> buyTakeProfitError
                        "Sell stop loss must be above entry price" -> sellStopLossError
                        "Sell take profit must be below entry price" -> sellTakeProfitError
                        else -> failure.message ?: genericTradeValidationError
                    }
                }
            }, modifier = Modifier.testTag("trade_save")) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
internal fun TradeSetupEditorDialog(
    initial: TradeSetup?,
    onDismiss: () -> Unit,
    onSave: (TradeSetup) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var rulesText by remember(initial) { mutableStateOf(initial?.rules?.joinToString("\n") { it.title }.orEmpty()) }
    var error by remember(initial) { mutableStateOf<String?>(null) }
    val invalidSetupMessage = stringResource(R.string.trade_setup_invalid)
    val setupNameRequiredMessage = stringResource(R.string.trade_setup_name_required)
    val setupRuleLimitMessage = stringResource(R.string.trade_setup_rule_limit)
    val setupRuleDuplicateMessage = stringResource(R.string.trade_setup_rule_duplicate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trade_setup_create_title else R.string.trade_setup_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    name,
                    { name = it.take(64); error = null },
                    label = { Text(stringResource(R.string.trade_setup_name)) },
                    singleLine = true,
                    modifier = Modifier.testTag("trade_setup_name"),
                )
                OutlinedTextField(
                    description,
                    { description = it.take(500); error = null },
                    label = { Text(stringResource(R.string.trade_setup_description_field)) },
                    minLines = 2,
                )
                OutlinedTextField(
                    rulesText,
                    { rulesText = it; error = null },
                    label = { Text(stringResource(R.string.trade_setup_rules_field)) },
                    supportingText = { Text(stringResource(R.string.trade_setup_rules_help)) },
                    minLines = 4,
                    modifier = Modifier.testTag("trade_setup_rules"),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        val normalizedName = name.trim()
                        val rules = rulesText.lines().map(String::trim).filter(String::isNotEmpty)
                        require(normalizedName.isNotBlank()) { setupNameRequiredMessage }
                        require(rules.size <= 12) { setupRuleLimitMessage }
                        require(rules.distinct().size == rules.size) { setupRuleDuplicateMessage }
                        val oldRules = initial?.rules.orEmpty()
                        val now = System.currentTimeMillis()
                        onSave(
                            TradeSetup(
                                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                name = normalizedName,
                                description = description.trim().ifBlank { null },
                                rules = rules.mapIndexed { index, title ->
                                    oldRules.getOrNull(index)?.copy(title = title) ?: TradeSetupRule(title = title)
                                },
                                isArchived = false,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.createdAtEpochMillis ?: now),
                            ),
                        )
                    } catch (failure: IllegalArgumentException) {
                        error = failure.message ?: invalidSetupMessage
                    }
                },
                modifier = Modifier.testTag("trade_setup_save"),
            ) { Text(stringResource(R.string.trade_setup_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun EmotionRatingRow(
    title: String,
    selected: Int?,
    testTag: String,
    onSelected: (Int?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            FilterChip(
                selected = selected == null,
                onClick = { onSelected(null) },
                label = { Text(stringResource(R.string.trade_optional_not_set)) },
                modifier = Modifier.testTag("${testTag}_none"),
            )
            (1..5).forEach { rating ->
                FilterChip(
                    selected = selected == rating,
                    onClick = { onSelected(rating) },
                    label = { Text(PersianDigits.toPersian(rating.toString())) },
                    modifier = Modifier.testTag("${testTag}_$rating"),
                )
            }
        }
    }
}

internal fun mistakeTagResource(tag: String): Int = when (tag) {
    TradeMistakeTag.FOMO.name -> R.string.trade_mistake_fomo
    TradeMistakeTag.REVENGE.name -> R.string.trade_mistake_revenge
    TradeMistakeTag.EARLY_ENTRY.name -> R.string.trade_mistake_early_entry
    TradeMistakeTag.LATE_ENTRY.name -> R.string.trade_mistake_late_entry
    TradeMistakeTag.EARLY_EXIT.name -> R.string.trade_mistake_early_exit
    TradeMistakeTag.MOVED_STOP.name -> R.string.trade_mistake_moved_stop
    TradeMistakeTag.OVERRISK.name -> R.string.trade_mistake_overrisk
    TradeMistakeTag.IGNORED_SETUP.name -> R.string.trade_mistake_ignored_setup
    TradeMistakeTag.OVERTRADING.name -> R.string.trade_mistake_overtrading
    else -> R.string.trade_mistake_no_plan
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onChecked: (Boolean) -> Unit,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, modifier = Modifier.padding(top = TraderSpacing.md), style = MaterialTheme.typography.bodyMedium)
    }
}
