package com.meyadmate.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meyadmate.app.R
import com.meyadmate.app.data.ItemType
import com.meyadmate.app.util.formatDate
import com.meyadmate.app.util.statusOf
import java.util.Locale

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(vm: MeyadViewModel, id: Long, onBack: () -> Unit, onEdit: (String, Long) -> Unit) {
    val itemFlow = remember(id) { vm.repo.observeItem(id) }
    val reminderFlow = remember(id) { vm.repo.observeReminders(id) }
    val item by itemFlow.collectAsStateWithLifecycle(initialValue = null)
    val reminders by reminderFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_text)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.delete(id) { onBack() } }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    Scaffold(
        topBar = {
            MeyadTopBar(
                title = stringResource(R.string.title_item_details),
                navigation = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) } },
                actions = {
                    IconButton(onClick = { item?.let { onEdit(it.type, it.id) } }) { Icon(Icons.Outlined.Edit, stringResource(R.string.edit)) }
                },
            )
        },
    ) { padding ->
        val current = item
        if (current == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(current.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(categoryLabel(current.type, current.category), color = MaterialTheme.colorScheme.onSurfaceVariant)
            StatusChip(current.type, statusOf(current.targetDate))

            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(daysText(current.targetDate), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            SectionCard(stringResource(R.string.title_item_details)) {
                InfoRow(
                    stringResource(if (current.type == ItemType.WARRANTY) R.string.details_warranty_end else R.string.details_expiry),
                    formatDate(current.targetDate),
                )
                current.purchaseDate?.let { InfoRow(stringResource(R.string.details_purchase), formatDate(it)) }
                current.price?.let { InfoRow(stringResource(R.string.details_price), "৳ " + String.format(Locale.getDefault(), "%,.0f", it)) }
            }

            SectionCard(stringResource(R.string.section_reminders)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminders.filter { it.enabled }.forEach { r ->
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(if (r.daysBefore == 0) stringResource(R.string.reminder_day_of)
                                else pluralStringResource(R.plurals.reminder_chip_days, r.daysBefore, r.daysBefore))
                            },
                        )
                    }
                }
            }

            current.notes?.let { SectionCard(stringResource(R.string.section_notes)) { Text(it) } }

            OutlinedButton(
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.delete)) }
        }
    }
}
