package com.meyadmate.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meyadmate.app.R
import com.meyadmate.app.data.Item
import com.meyadmate.app.data.ItemType
import com.meyadmate.app.util.*

data class Cat(val key: String, @StringRes val label: Int)

val expiryCategories = listOf(
    Cat("food", R.string.cat_food), Cat("medicine", R.string.cat_medicine),
    Cat("cosmetics", R.string.cat_cosmetics), Cat("household", R.string.cat_household),
    Cat("documents", R.string.cat_documents), Cat("other", R.string.cat_other),
)
val warrantyCategories = listOf(
    Cat("smartphone", R.string.cat_smartphone), Cat("laptop", R.string.cat_laptop),
    Cat("appliance", R.string.cat_appliance), Cat("electronics", R.string.cat_electronics),
    Cat("accessories", R.string.cat_accessories), Cat("other", R.string.cat_other),
)
val reminderOptions = listOf(30, 7, 3, 1, 0)

@Composable
fun categoryLabel(type: String, key: String): String {
    val list = if (type == ItemType.WARRANTY) warrantyCategories else expiryCategories
    val cat = list.firstOrNull { it.key == key } ?: return key
    return stringResource(cat.label)
}

@Composable
fun daysText(target: Long): String {
    val d = daysLeft(target)
    return when {
        d == 0 -> stringResource(R.string.days_today)
        d > 0 -> pluralStringResource(R.plurals.days_left, d, d)
        else -> pluralStringResource(R.plurals.days_ago, -d, -d)
    }
}

/** Amber header band used on every screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeyadTopBar(
    title: String,
    navigation: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { Text(title, fontWeight = FontWeight.ExtraBold) },
        navigationIcon = navigation,
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    )
}

@Composable
fun LogoMark(size: Dp = 36.dp) {
    Box(
        Modifier.padding(start = 12.dp).size(size)
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Outlined.EventAvailable, stringResource(R.string.app_name), tint = Color.White, modifier = Modifier.size(size * 0.62f))
    }
}

@Composable
fun StatusChip(type: String, status: ItemStatus) {
    val (bg, fg) = when (status) {
        ItemStatus.SAFE -> Color(0xFFDDF4EF) to Color(0xFF0B5F58)
        ItemStatus.EXPIRING_SOON -> Color(0xFFFDE9C8) to Color(0xFF8A3C07)
        ItemStatus.EXPIRED -> Color(0xFFFBE0DC) to Color(0xFF9B1C12)
    }
    val label = when (status) {
        ItemStatus.SAFE -> if (type == ItemType.WARRANTY) R.string.status_active else R.string.status_safe
        ItemStatus.EXPIRING_SOON -> R.string.status_soon
        ItemStatus.EXPIRED -> R.string.status_expired
    }
    Text(
        stringResource(label), color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(bg, RoundedCornerShape(99.dp)).padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemCard(item: Item, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(categoryLabel(item.type, item.category), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${formatDate(item.targetDate)} · ${daysText(item.targetDate)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusChip(item.type, statusOf(item.targetDate))
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderChips(selected: Set<Int>, onChange: (Set<Int>) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        reminderOptions.forEach { d ->
            val on = d in selected
            FilterChip(
                selected = on,
                onClick = { onChange(if (on) selected - d else selected + d) },
                label = { Text(if (d == 0) stringResource(R.string.reminder_day_of) else pluralStringResource(R.plurals.reminder_chip_days, d, d)) },
                leadingIcon = if (on) { { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) } } else null,
            )
        }
    }
}
