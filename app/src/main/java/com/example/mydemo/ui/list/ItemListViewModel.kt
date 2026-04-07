package com.example.mydemo.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mydemo.PantryApp
import com.example.mydemo.data.Item
import com.example.mydemo.data.ItemRepository
import com.example.mydemo.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ItemListUiState(
    val items: List<Item> = emptyList(),
    val today: Long = LocalDate.now().toEpochDay(),
    val thresholdDays: Int = SettingsRepository.DEFAULT_THRESHOLD,
)

class ItemListViewModel(
    private val repo: ItemRepository,
    settings: SettingsRepository,
) : ViewModel() {

    val uiState = combine(
        repo.observeAll(),
        settings.expiryThresholdDays,
    ) { items, threshold ->
        ItemListUiState(items = items, thresholdDays = threshold)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ItemListUiState())

    fun delete(item: Item) {
        viewModelScope.launch { repo.delete(item) }
    }

    companion object {
        fun factory(app: PantryApp): ViewModelProvider.Factory = viewModelFactory {
            initializer { ItemListViewModel(app.itemRepository, app.settingsRepository) }
        }
    }
}
