package com.example.animedex.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import com.example.animedex.data.AnimeDatabase

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    animeId: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vm: DetailViewModel = viewModel(
        key = "detail_$animeId",
        factory = viewModelFactory {
            initializer {
                DetailViewModel(animeId, AnimeDatabase.get(context.applicationContext).animeDao())
            }
        }
    )

    val animeDetail by vm.animeDetail.collectAsStateWithLifecycle()
    val characters by vm.characters.collectAsStateWithLifecycle()
    val studio by vm.studio.collectAsStateWithLifecycle()

    animeDetail?.let { detail ->
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = detail.anime.imageUrl,
                        contentDescription = detail.anime.title,
                        modifier = Modifier.size(150.dp, 220.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = detail.anime.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(text = "Score: ${detail.anime.score}", style = MaterialTheme.typography.bodyLarge)
                        if (!studio.isNullOrBlank()) {
                            Text(text = "Studio: $studio", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (detail.genres.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        detail.genres.forEach { genre ->
                            SuggestionChip(onClick = {}, label = { Text(genre.name) })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = detail.anime.synopsis ?: "No synopsis available.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text(text = "Characters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(characters) { character ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    AsyncImage(
                        model = character.imageUrl,
                        contentDescription = character.name,
                        modifier = Modifier.size(60.dp, 90.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = character.name ?: "Unknown", style = MaterialTheme.typography.titleMedium)
                        Text(text = character.role, style = MaterialTheme.typography.bodyMedium)
                        if (!character.voiceActor.isNullOrBlank()) {
                            Text(text = "VA: ${character.voiceActor}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    } ?: run {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}