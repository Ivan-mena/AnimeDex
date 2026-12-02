package com.example.animedex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animedex.data.AnimeDao
import com.example.animedex.data.AnimeWithGenres
import com.example.animedex.data.CharacterWithVoice
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DetailViewModel(
    animeId: Int,
    dao: AnimeDao
) : ViewModel() {
    val animeDetail: StateFlow<AnimeWithGenres?> = dao.detail(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val characters: StateFlow<List<CharacterWithVoice>> = dao.getCharactersForAnime(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val studio: StateFlow<String?> = dao.getStudioForAnime(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}