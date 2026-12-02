package com.example.animedex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animedex.data.SettingsRepository
import com.example.animedex.data.SortOrder
import com.example.animedex.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val settings = repository.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserSettings(SortOrder.RANK, 0f, false, emptySet())
    )

    fun setSort(sort: SortOrder) = viewModelScope.launch {
        repository.setSort(sort)
    }

    fun setMinScore(score: Float) = viewModelScope.launch {
        repository.setMinScore(score)
    }

    fun setDarkTheme(isDark: Boolean) = viewModelScope.launch {
        repository.setDarkTheme(isDark)
    }
}