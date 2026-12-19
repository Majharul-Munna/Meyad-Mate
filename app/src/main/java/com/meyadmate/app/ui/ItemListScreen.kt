package com.meyadmate.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meyadmate.app.R
import com.meyadmate.app.data.ItemType
import com.meyadmate.app.util.ItemStatus
import com.meyadmate.app.util.statusOf

enum class ItemFilter(val label: Int) {
    ALL(R.string.filter_all), ACTIVE(R.string.filter_active), SOON(R.string.filter_soon), EXPIRED(R.string.filter_expired)
}

enum class ItemSort(val label: Int) {
    NEAREST(R.string.sort_nearest), RECENT(R.string.sort_recent), NAME(R.string.sort_name)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemListScreen(vm: MeyadViewModel, type: String, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val all by vm.items.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(ItemFilter.ALL) }
    var sort by remember { mutableStateOf(ItemSort.NEAREST) }
    var sortMenu by remember { mutableStateOf(false) }
    val isExpiry = type == ItemType.EXPIRY
    val filters = if (isExpiry) listOf(ItemFilter.ALL, ItemFilter.SOON, ItemFilter.EXPIRED)
    else listOf(ItemFilter.ALL, ItemFilter.ACTIVE, ItemFilter.SOON, ItemFilter.EXPIRED)

    val list = all.filter { it.type == type }
        .filter {
            when (filter) {
                ItemFilter.ALL -> true
                ItemFilter.ACTIVE -> statusOf(it.targetDate) == ItemStatus.SAFE
                ItemFilter.SOON -> statusOf(it.targetDate) == ItemStatus.EXPIRING_SOON
                ItemFilter.EXPIRED -> statusOf(it.targetDate) == ItemStatus.EXPIRED
            }
        }
        .let { l ->
            when (sort) {
                ItemSort.NEAREST -> l.sortedBy { it.targetDate }
                ItemSort.RECENT -> l.sortedByDescending { it.createdAt }
                ItemSort.NAME -> l.sortedBy { it.name.lowercase() }
            }
        }

    Scaffold(
        topBar = { MeyadTopBar(stringResource(if (isExpiry) R.string.title_expiry_items else R.string.title_warranties)) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(if (isExpiry) R.string.add_expiry_item else R.string.add_warranty)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    filters.forEach { f ->
                        FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(stringResource(f.label)) })
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box {
                        TextButton(onClick = { sortMenu = true }) {
                            Icon(Icons.Outlined.Sort, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.sort_label) + ": " + stringResource(sort.label))
                        }
                        DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            ItemSort.entries.forEach { s ->
                                DropdownMenuItem(text = { Text(stringResource(s.label)) }, onClick = { sort = s; sortMenu = false })
                            }
                        }
                    }
                }
            }
            if (list.isEmpty()) {
                item { Text(stringResource(R.string.empty_list), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(list, key = { it.id }) { ItemCard(it) { onOpen(it.id) } }
            }
            item { Spacer(Modifier.height(72.dp)) } // room for the floating button
        }
    }
}
