package com.example.animedex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animedex.AnimeEntity
import com.example.animedex.data.AnimeDao
import com.example.animedex.data.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val dao: AnimeDao,
    private val settingsRepo: SettingsRepository
) : ViewModel() {
    val favorites: StateFlow<List<AnimeEntity>> = settingsRepo.settings
        .map { it.favorites.toList() }
        .flatMapLatest { ids ->
            if (ids.isEmpty()) flowOf(emptyList())
            else dao.getFavorites(ids)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings = settingsRepo.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        com.example.animedex.data.UserSettings(com.example.animedex.data.SortOrder.RANK, 0f, false, emptySet())
    )

    fun toggleFavorite(id: Int) {
        viewModelScope.launch {
            settingsRepo.toggleFavorite(id)
        }
    }
}