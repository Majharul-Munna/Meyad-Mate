package com.meyadmate.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.meyadmate.app.data.Item
import com.meyadmate.app.data.ItemRepository
import com.meyadmate.app.data.Prefs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MeyadViewModel(app: Application) : AndroidViewModel(app) {
    val repo = ItemRepository(app)
    val prefs = Prefs(app)

    val items: StateFlow<List<Item>> =
        repo.allItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(item: Item, days: Set<Int>, onDone: () -> Unit) {
        viewModelScope.launch { repo.save(item, days); onDone() }
    }

    fun delete(id: Long, onDone: () -> Unit) {
        viewModelScope.launch { repo.delete(id); onDone() }
    }
}
