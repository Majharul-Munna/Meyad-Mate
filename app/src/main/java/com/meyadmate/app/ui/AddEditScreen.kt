package com.meyadmate.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.meyadmate.app.R
import com.meyadmate.app.data.Item
import com.meyadmate.app.data.ItemType
import com.meyadmate.app.util.formatDate
import com.meyadmate.app.util.todayEpoch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(label: String, value: Long?, error: Int?, hint: String? = null, onPick: (Long) -> Unit) {
    var show by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value?.let { formatDate(it) } ?: "",
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        isError = error != null,
        supportingText = {
            val message = error?.let { stringResource(it) } ?: hint
            if (message != null) Text(message)
        },
        trailingIcon = { IconButton(onClick = { show = true }) { Icon(Icons.Outlined.CalendarMonth, null) } },
        modifier = Modifier.fillMaxWidth(),
    )
    if (show) {
        // DatePicker works in UTC milliseconds, so convert to/from a date-only epoch day.
        val state = rememberDatePickerState(
            initialSelectedDateMillis = value?.let { LocalDate.ofEpochDay(it).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() },
        )
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()) }
                    show = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditScreen(vm: MeyadViewModel, initialType: String, itemId: Long, onClose: () -> Unit) {
    val context = LocalContext.current
    val editing = itemId > 0
    var type by remember { mutableStateOf(initialType) }
    var original by remember { mutableStateOf<Item?>(null) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var purchase by remember { mutableStateOf<Long?>(null) }
    var target by remember { mutableStateOf<Long?>(null) }
    var duration by remember { mutableStateOf<Int?>(null) }
    var price by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var days by remember { mutableStateOf(vm.prefs.defaultDays) }
    var errors by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var showRationale by remember { mutableStateOf(false) }

    val categories = if (type == ItemType.WARRANTY) warrantyCategories else expiryCategories
    val selectedCategory = if (categories.any { it.key == category }) category else categories.first().key

    LaunchedEffect(itemId) {
        if (editing) {
            vm.repo.get(itemId)?.let { item ->
                original = item; type = item.type; name = item.name; category = item.category
                purchase = item.purchaseDate; target = item.targetDate; notes = item.notes ?: ""
                price = item.price?.let { p -> if (p % 1.0 == 0.0) p.toLong().toString() else p.toString() } ?: ""
            }
            days = vm.repo.remindersFor(itemId).filter { it.enabled }.map { it.daysBefore }.toSet()
        }
    }

    fun doSave() {
        val now = System.currentTimeMillis()
        val item = Item(
            id = if (editing) itemId else 0,
            name = name.trim(), type = type, category = selectedCategory,
            targetDate = target!!, purchaseDate = purchase,
            price = price.trim().toDoubleOrNull(), notes = notes.trim().ifEmpty { null },
            createdAt = original?.createdAt ?: now, updatedAt = now,
        )
        vm.save(item, days) { onClose() }
    }

    fun validate(): Boolean {
        val e = mutableMapOf<String, Int>()
        val t = target
        val p = purchase
        if (name.isBlank()) e["name"] = R.string.error_name_required
        if (t == null) e["target"] = R.string.error_date_required
        if (type == ItemType.WARRANTY) {
            if (p == null) e["purchase"] = R.string.error_purchase_required
            else if (t != null && t < p) e["target"] = R.string.error_end_before_purchase
        }
        if (price.isNotBlank()) {
            val v = price.trim().toDoubleOrNull()
            if (v == null || v < 0) e["price"] = R.string.error_price
        }
        errors = e
        return e.isEmpty()
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { doSave() }
    val needsPermission = Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
        !vm.prefs.permissionAsked

    fun onSaveClick() {
        if (!validate()) return
        if (needsPermission) showRationale = true else doSave()
    }

    if (showRationale) {
        // Explain the value of reminders first, and only ever ask once.
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.perm_title)) },
            text = { Text(stringResource(R.string.perm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false; vm.prefs.permissionAsked = true
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text(stringResource(R.string.perm_allow)) }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false; vm.prefs.permissionAsked = true; doSave() }) {
                    Text(stringResource(R.string.perm_skip))
                }
            },
        )
    }

    val isWarranty = type == ItemType.WARRANTY
    Scaffold(
        topBar = {
            MeyadTopBar(
                title = stringResource(R.string.title_add_item),
                navigation = { IconButton(onClick = onClose) { Icon(Icons.Filled.Close, stringResource(R.string.cancel)) } },
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Button(onClick = { onSaveClick() }, modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)) {
                    Text(stringResource(if (isWarranty) R.string.save_warranty else R.string.save_expiry))
                }
            }
        },
    ) { padding ->
        val focusManager = LocalFocusManager.current
        Column(
            Modifier.padding(padding)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { focusManager.clearFocus() }
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(ItemType.EXPIRY to R.string.type_expiry, ItemType.WARRANTY to R.string.type_warranty)
                    .forEachIndexed { index, (t, label) ->
                        SegmentedButton(
                            selected = type == t,
                            onClick = { if (!editing) type = t },
                            shape = SegmentedButtonDefaults.itemShape(index, 2),
                            enabled = !editing || type == t,
                        ) { Text(stringResource(label)) }
                    }
            }

            SectionCard(stringResource(R.string.section_details)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    label = { Text(stringResource(R.string.label_name)) },
                    isError = errors["name"] != null,
                    supportingText = { errors["name"]?.let { Text(stringResource(it)) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.label_category), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { c ->
                        FilterChip(selected = selectedCategory == c.key, onClick = { category = c.key }, label = { Text(stringResource(c.label)) })
                    }
                }
                OutlinedTextField(
                    value = price, onValueChange = { price = it }, singleLine = true,
                    label = { Text(stringResource(R.string.label_price)) },
                    isError = errors["price"] != null,
                    supportingText = { errors["price"]?.let { Text(stringResource(it)) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SectionCard(stringResource(R.string.section_dates)) {
                if (isWarranty) {
                    DateField(stringResource(R.string.label_purchase_required), purchase, errors["purchase"]) { purchase = it; duration = null }
                    Text(stringResource(R.string.label_duration), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3 to R.string.dur_3m, 6 to R.string.dur_6m, 12 to R.string.dur_1y, 24 to R.string.dur_2y).forEach { (months, label) ->
                            FilterChip(
                                selected = duration == months,
                                onClick = {
                                    val p = purchase
                                    if (p == null) {
                                        errors = errors + ("purchase" to R.string.error_choose_purchase_first)
                                    } else {
                                        // End date is calculated, but stays editable below.
                                        target = LocalDate.ofEpochDay(p).plusMonths(months.toLong()).toEpochDay()
                                        duration = months
                                    }
                                },
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                    DateField(stringResource(R.string.label_warranty_end), target, errors["target"]) { target = it; duration = null }
                } else {
                    val pastHint = target?.takeIf { it < todayEpoch() }?.let { stringResource(R.string.hint_past_date) }
                    DateField(stringResource(R.string.label_expiry_date), target, errors["target"], pastHint) { target = it }
                    DateField(stringResource(R.string.label_purchase_optional), purchase, null) { purchase = it }
                }
            }

            SectionCard(stringResource(R.string.section_reminders)) {
                ReminderChips(days) { days = it }
                Text(stringResource(R.string.reminders_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            SectionCard(stringResource(R.string.section_notes)) {
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it }, minLines = 3,
                    label = { Text(stringResource(R.string.label_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
