package com.example.animedex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animedex.AnimeEntity
import com.example.animedex.data.AnimeDao
import com.example.animedex.data.SettingsRepository
import com.example.animedex.data.SortOrder
import com.example.animedex.data.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val dao: AnimeDao,
    private val settingsRepo: SettingsRepository
) : ViewModel() {

    val query = MutableStateFlow("")

    val settings = settingsRepo.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings(SortOrder.RANK, 0f, false, emptySet())
        )

    val animes: StateFlow<List<AnimeEntity>> = combine(
        query.debounce(300),
        settings
    ) { text, config ->
        Pair(text, config)
    }.flatMapLatest { (text, config) ->
        dao.searchWithFilters(text, config.minScore, config.sort.name)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleFavorite(id: Int) {
        viewModelScope.launch {
            settingsRepo.toggleFavorite(id)
        }
    }
}