package com.meyadmate.app.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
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
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_privacy)) },
                        modifier = Modifier.clickable { showPrivacyDialog = true }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_about)) },
                        modifier = Modifier.clickable { showAboutDialog = true }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_version)) },
                        trailingContent = { Text(version) },
                    )
                }
            }
        }

        if (showAboutDialog) {
            val isEnglish = language == "en"
            val aboutTitle = if (isEnglish) "About the app" else "মেয়াদমেট সম্পর্কে"
            val aboutText = if (isEnglish) {
                "ABOUT MEYADMATE\n\nMeyadMate keeps track of expiry dates and warranty deadlines in one simple app. Save an item, set its date, and MeyadMate reminds you before it runs out. Everything stays on your phone, with no account and no internet needed.\n\nHOW TO USE\n\n• On the Home screen, tap Add Expiry Item or Add Warranty.\n• Enter the name, choose a category and pick the date. For a warranty, add the purchase date and choose a duration to fill in the end date.\n• Keep the default reminders or choose your own, then tap Save.\n• Check Home to see what is expiring soon. Open any item to edit or delete it.\n• When a reminder arrives, tap it to open that item.\n\nBENEFITS\n\n• Never miss an expiry or warranty date\n• Avoid using expired food or medicine\n• Get repairs while the warranty is still valid\n• Works offline, with no login\n• Your data stays private on your phone\n• Available in Bangla and English\n\nReminders arrive around 9:00 AM. Some phones may delay them when battery saver is on.\n\n© MeyadMate. All rights reserved."
            } else {
                "মেয়াদমেট সম্পর্কে\n\nমেয়াদমেট এক অ্যাপেই পণ্যের মেয়াদ এবং ওয়ারেন্টির শেষ তারিখ মনে রাখে। একটি আইটেম সংরক্ষণ করে তারিখ দিন, শেষ হওয়ার আগে MeyadMate আপনাকে মনে করিয়ে দেবে। সবকিছু আপনার ফোনেই থাকে, কোনো অ্যাকাউন্ট বা ইন্টারনেট লাগে না।\n\nকীভাবে ব্যবহার করবেন\n\n১. হোম স্ক্রিনে \"মেয়াদ আইটেম যোগ করুন\" বা \"ওয়ারেন্টি যোগ করুন\" চাপুন।\n২. নাম লিখুন, ক্যাটেগরি বেছে নিন এবং তারিখ দিন। ওয়ারেন্টির জন্য কেনার তারিখ দিয়ে মেয়াদ বেছে নিলে শেষের তারিখ নিজে থেকেই বসে যাবে।\n৩. ডিফল্ট রিমাইন্ডার রাখুন বা নিজের মতো বেছে নিয়ে সংরক্ষণ করুন।\n৪. হোম স্ক্রিনে দেখুন কী শিগগির শেষ হচ্ছে। যেকোনো আইটেম খুলে সম্পাদনা বা মুছে ফেলতে পারবেন।\n৫. রিমাইন্ডার এলে সেটিতে চাপ দিলে ওই আইটেম খুলবে।\n\nসুবিধা\n\n• মেয়াদ বা ওয়ারেন্টির তারিখ আর ভুলে যাবেন না\n• মেয়াদোত্তীর্ণ খাবার বা ওষুধ ব্যবহার এড়ান\n• ওয়ারেন্টি থাকতেই মেরামতের সুযোগ নিন\n• ইন্টারনেট ও লগইন ছাড়াই চলে\n• আপনার তথ্য শুধু আপনার ফোনে থাকে\n• বাংলা ও ইংরেজি দুই ভাষাতেই পাওয়া যায়\n\nরিমাইন্ডার সাধারণত সকাল ৯টার দিকে আসে। ব্যাটারি সেভার চালু থাকলে কিছু ফোনে দেরি হতে পারে।\n\n© MeyadMate. সর্বস্বত্ব সংরক্ষিত।"
            }
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = { Text(aboutTitle, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                    ) {
                        Text(aboutText, style = MaterialTheme.typography.bodyMedium)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAboutDialog = false }) {
                        Text(stringResource(R.string.ok))
                    }
                },
            )
        }

        if (showPrivacyDialog) {
            val isEnglish = language == "en"
            val privacyTitle = if (isEnglish) "Privacy Policy" else "গোপনীয়তা নীতি"
            val privacyText = if (isEnglish) {
                "Privacy Policy\n\nMeyadMate respects your privacy. All your data (items, dates, reminders) is stored 100% locally on your device using local SQLite (Room database). We do not collect, transmit, or share any personal information or usage data with any servers or third parties. Your data remains entirely private and under your control."
            } else {
                "গোপনীয়তা নীতি\n\nমেয়াদমেট আপনার গোপনীয়তাকে সম্মান করে। আপনার সমস্ত ডেটা (আইটেম, তারিখ, রিমাইন্ডার) স্থানীয়ভাবে আপনার ডিভাইসেই সুরক্ষিত থাকে (রুম ডাটাবেস ব্যবহার করে)। আমরা কোনো ব্যক্তিগত তথ্য বা ব্যবহার ডেটা সংগ্রহ, প্রেরণ বা কোনো সার্ভার বা তৃতীয় পক্ষের সাথে ভাগ করি না। আপনার ডেটা সম্পূর্ণ ব্যক্তিগত এবং আপনার নিয়ন্ত্রণে থাকে।"
            }
            AlertDialog(
                onDismissRequest = { showPrivacyDialog = false },
                title = { Text(privacyTitle, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                    ) {
                        Text(privacyText, style = MaterialTheme.typography.bodyMedium)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showPrivacyDialog = false }) {
                        Text(stringResource(R.string.ok))
                    }
                },
            )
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
