package com.meyadmate.app.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.meyadmate.app.R
import com.meyadmate.app.reminder.NotificationHelper

@Composable
fun SettingsScreen(vm: MeyadViewModel) {
    val context = LocalContext.current
    var notificationsOn by remember { mutableStateOf(vm.prefs.notificationsEnabled) }
    var defaultDays by remember { mutableStateOf(vm.prefs.defaultDays) }
    var isChangingLanguage by remember { mutableStateOf(false) }
    val language = AppCompatDelegate.getApplicationLocales().toLanguageTags().take(2).ifEmpty { vm.prefs.language }
    val allowed = NotificationHelper.canPost(context)
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "" }

    Box(Modifier.fillMaxSize()) {
        Scaffold(topBar = { MeyadTopBar(stringResource(R.string.title_settings)) }) { padding ->
            Column(
                Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SectionCard(stringResource(R.string.settings_language)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == "bn",
                            onClick = {
                                if (language != "bn") {
                                    isChangingLanguage = true
                                    vm.prefs.language = "bn"
                                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("bn"))
                                }
                            },
                            label = { Text(stringResource(R.string.lang_bn)) },
                        )
                        FilterChip(
                            selected = language == "en",
                            onClick = {
                                if (language != "en") {
                                    isChangingLanguage = true
                                    vm.prefs.language = "en"
                                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
                                }
                            },
                            label = { Text(stringResource(R.string.lang_en)) },
                        )
                    }
                }

                SectionCard(stringResource(R.string.settings_notifications)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            stringResource(if (allowed) R.string.notif_status_allowed else R.string.notif_status_blocked),
                            modifier = Modifier.weight(1f),
                        )
                        Switch(checked = notificationsOn, onCheckedChange = { notificationsOn = it; vm.prefs.notificationsEnabled = it })
                    }
                    FilledTonalButton(
                        onClick = {
                            NotificationHelper.show(
                                context, 7, -1,
                                context.getString(R.string.test_notif_title), context.getString(R.string.test_notif_body),
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) { Text(stringResource(R.string.settings_test_notification)) }
                }

                SectionCard(stringResource(R.string.settings_default_reminders)) {
                    ReminderChips(defaultDays) { defaultDays = it; vm.prefs.defaultDays = it }
                }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    ListItem(headlineContent = { Text(stringResource(R.string.settings_privacy)) })
                    HorizontalDivider()
                    ListItem(headlineContent = { Text(stringResource(R.string.settings_about)) })
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_version)) },
                        trailingContent = { Text(version) },
                    )
                }
            }
        }

        if (isChangingLanguage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.changing_language), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
