package com.meyadmate.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.meyadmate.app.R
import com.meyadmate.app.data.ItemType
import com.meyadmate.app.util.ItemStatus
import com.meyadmate.app.util.daysLeft
import com.meyadmate.app.util.statusOf

@Composable
private fun SummaryCard(value: Int, label: Int, modifier: Modifier, container: Color = Color.White, valueColor: Color = Color.Unspecified) {
    Card(
        modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(value.toString(), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
            Text(stringResource(label), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun HomeScreen(vm: MeyadViewModel, onAdd: (String) -> Unit, onOpen: (Long) -> Unit) {
    val items by vm.items.collectAsStateWithLifecycle()
    // All counts are calculated from saved records, never hardcoded.
    val soon = items.count { statusOf(it.targetDate) == ItemStatus.EXPIRING_SOON }
    val expired = items.count { statusOf(it.targetDate) == ItemStatus.EXPIRED }
    val activeWarranties = items.count { it.type == ItemType.WARRANTY && statusOf(it.targetDate) != ItemStatus.EXPIRED }
    val upcoming = items.filter { daysLeft(it.targetDate) >= 0 }.take(5)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showRationale by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.prefs.permissionAsked = true
    }
    val needsPermission = Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
        !vm.prefs.permissionAsked

    LaunchedEffect(needsPermission) {
        if (needsPermission) {
            showRationale = true
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.perm_title)) },
            text = { Text(stringResource(R.string.perm_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    vm.prefs.permissionAsked = true
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text(stringResource(R.string.perm_allow)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRationale = false
                    vm.prefs.permissionAsked = true
                }) { Text(stringResource(R.string.perm_skip)) }
            },
        )
    }

    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = { Text(stringResource(R.string.upcoming_reminders)) },
            text = {
                if (upcoming.isEmpty()) {
                    Text(stringResource(R.string.no_notifications))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        upcoming.forEach { item ->
                            Surface(
                                onClick = {
                                    showNotificationDialog = false
                                    onOpen(item.id)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Column(Modifier.padding(10.dp).fillMaxWidth()) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${formatDate(item.targetDate)} · ${daysText(item.targetDate)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationDialog = false }) {
                    Text(stringResource(R.string.ok))
                }
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            MeyadTopBar(
                title = stringResource(R.string.app_name),
                navigation = { LogoMark() },
                actions = {
                    Box {
                        IconButton(onClick = { showNotificationDialog = true }) {
                            Icon(Icons.Outlined.Notifications, null)
                        }
                        if (upcoming.isNotEmpty()) {
                            Badge(
                                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = 6.dp),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard(items.size, R.string.summary_total, Modifier.weight(1f))
                    SummaryCard(soon, R.string.summary_soon, Modifier.weight(1f), MaterialTheme.colorScheme.secondaryContainer)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard(expired, R.string.summary_expired, Modifier.weight(1f), valueColor = MaterialTheme.colorScheme.error)
                    SummaryCard(activeWarranties, R.string.summary_active_warranties, Modifier.weight(1f), valueColor = Color(0xFF0B5F58))
                }
            }
            item { Text(stringResource(R.string.upcoming_reminders), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            if (upcoming.isEmpty()) {
                item { Text(stringResource(R.string.empty_upcoming), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(upcoming, key = { it.id }) { ItemCard(it) { onOpen(it.id) } }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = { onAdd(ItemType.EXPIRY) }, modifier = Modifier.weight(1f).height(52.dp)) {
                        Text("+ " + stringResource(R.string.add_expiry_item), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    FilledTonalButton(onClick = { onAdd(ItemType.WARRANTY) }, modifier = Modifier.weight(1f).height(52.dp)) {
                        Text("+ " + stringResource(R.string.add_warranty), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            // Phase 5: AdMob banner goes here (bottom of Home only).
        }
    }
}
