package com.example.animedex.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import com.example.animedex.data.AnimeDatabase
import com.example.animedex.data.SettingsRepository

@Composable
fun FavoritesScreen(
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vm: FavoritesViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                FavoritesViewModel(
                    AnimeDatabase.get(context.applicationContext).animeDao(),
                    SettingsRepository(context.applicationContext)
                )
            }
        }
    )

    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    if (favorites.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No favorites yet.")
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(favorites, key = { it.animeId }) { anime ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { onNavigateToDetail(anime.animeId) }
                ) {
                    AsyncImage(
                        model = anime.imageUrl,
                        contentDescription = anime.title,
                        modifier = Modifier.size(100.dp, 150.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = anime.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = "Score: ${anime.score}", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Type: ${anime.type}", style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { vm.toggleFavorite(anime.animeId) }) {
                        Icon(
                            imageVector = if (settings.favorites.contains(anime.animeId)) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}