package com.ieselgrao.prueba_examen_api.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel
    , auth: FirebaseAuth
) {
    val showOnlyScored by homeViewModel.showOnlyScored.collectAsState()

    val userName = auth.currentUser?.email?.substringBefore("@") ?: "Usuario"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Lista de animes de $userName")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            BottomBar(
                showOnlyScored = showOnlyScored,
                onShowAll = { homeViewModel.toggleFilter() },
                onShowScored = { homeViewModel.toggleFilter() }
            )
        }
    ){ paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = homeViewModel.ghibliUIState) {
                is GhibliUIState.Loading -> LoadingContent()
                is GhibliUIState.Error -> ErrorContent(onRetry = { homeViewModel.loadGhibli() })
                is GhibliUIState.Success -> GhibliList(
                    animes = state.animes,
                    onSaveScore = { id, score ->
                        homeViewModel.savePersonalScore(id, score)
                    }
                )
            }
        }
    }
}

@Composable
fun BottomBar(
    showOnlyScored: Boolean,
    onShowAll: () -> Unit,
    onShowScored: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Todos") },
            label = { Text("Todos") },
            selected = !showOnlyScored,
            onClick = { if (showOnlyScored) onShowAll() }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Star, contentDescription = "Puntuados") },
            label = { Text("Puntuados") },
            selected = showOnlyScored,
            onClick = { if (!showOnlyScored) onShowScored() }
        )
    }
}

@Composable
fun GhibliList(
    animes: List<GhibliWhithScore>,
    onSaveScore: (String, String) -> Unit
) {
    if (animes.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No hay animes para mostrar",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(animes) { animeWithScore ->
                AnimeCard(
                    animeWithScore = animeWithScore,
                    onSaveScore = onSaveScore
                )
            }
        }
    }
}

@Composable
fun AnimeCard(
    animeWithScore: GhibliWhithScore,
    onSaveScore: (String, String) -> Unit
) {
    val anime = animeWithScore.ghibli
    var personalScoreText by remember { mutableStateOf(animeWithScore.personalScore) }

    LaunchedEffect(animeWithScore.personalScore) {
        personalScoreText = animeWithScore.personalScore
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = anime.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(anime.imageURL)
                        .crossfade(true)
                        .build(),
                    contentDescription = anime.title,
                    modifier = Modifier
                        .width(120.dp)
                        .height(170.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ID: ${anime.id}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Titulo: ${anime.title}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Titulo Original: ${anime.originalTitle}",
                        style = MaterialTheme.typography.bodyMedium
                    )


                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextField(
                            value = personalScoreText,
                            onValueChange = { personalScoreText = it },
                            label = { Text("Mi puntuación") },
                            placeholder = { Text("0-10") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )

                        IconButton(
                            onClick = {
                                onSaveScore(anime.id, personalScoreText)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Guardar puntuación",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorContent(onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Error",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = "Error al cargar los animes",
                style = MaterialTheme.typography.titleMedium
            )
            Button(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}