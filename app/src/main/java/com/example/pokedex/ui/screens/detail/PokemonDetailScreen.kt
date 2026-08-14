package com.example.pokedex.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pokedex.data.MoveSummary
import com.example.pokedex.data.Pokemon
import com.example.pokedex.data.SpecialForm
import com.example.pokedex.data.Stats
import com.example.pokedex.ui.components.TypeChip


@Composable
fun PokemonDetailScreen(
    pokemonId: String,
    onBackClick: () -> Unit,
    viewModel: PokemonDetailViewModel = viewModel()
) {
    LaunchedEffect(pokemonId) {
        viewModel.loadPokemon(pokemonId)
    }
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is PokemonDetailUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is PokemonDetailUiState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                ) {
                    Text("No se pudo cargar", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(state.message, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { viewModel.loadPokemon(pokemonId) }) { Text("Reintentar") }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                BackButton(onBackClick, Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(16.dp))
            }
            is PokemonDetailUiState.Success -> {
                PokemonDetailContent(state.pokemon, onBackClick)
            }
        }
    }
}

@Composable
private fun BackButton(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onBackClick, modifier = modifier) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
    }
}

private val tabTitles = listOf("About", "Stats", "Evolution", "Moves")

@Composable
private fun PokemonDetailContent(pokemon: Pokemon, onBackClick: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showShiny by remember { mutableStateOf(false) }
    val headerColor = pokemon.types.firstOrNull()?.color ?: Color(0xFF80CBC4)

    Column(modifier = Modifier.fillMaxSize()) {
        // Colored header panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerColor)
                .statusBarsPadding()
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                BackButton(onBackClick)
                if (pokemon.shinyArtworkUrl != null) {
                    IconButton(onClick = { showShiny = !showShiny }) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = "Toggle shiny",
                            tint = if (showShiny) Color(0xFFFFD54F) else Color.White
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "#${pokemon.id}",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    pokemon.name,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row {
                    pokemon.types.forEach { type ->
                        TypeChip(type = type)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
            }
            AsyncImage(
                model = if (showShiny) pokemon.shinyArtworkUrl else pokemon.artworkUrl,
                contentDescription = pokemon.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(top = 8.dp)
            )
        }

        // White content sheet with tabs
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            when (selectedTab) {
                0 -> AboutTab(pokemon)
                1 -> StatsTab(pokemon.stats)
                2 -> EvolutionTab(pokemon)
                3 -> MovesTab(pokemon.moves)
            }
        }
    }
}

@Composable
private fun AboutTab(pokemon: Pokemon) {
    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 16.dp)) {
        item { InfoRow("Height", "${pokemon.heightMeters} m") }
        item { InfoRow("Weight", "${pokemon.weightKg} kg") }
        item { InfoRow("Ability", pokemon.abilities) }
        if (pokemon.interestingFacts.isNotEmpty()) {
            item { Spacer(modifier = Modifier.height(12.dp)) }
            item {
                Text(
                    "Interesting facts",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(pokemon.interestingFacts.size) { i ->
                Text(
                    "* ${pokemon.interestingFacts[i]}",
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        Text(value, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun StatsTab(stats: Stats) {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 16.dp)) {
        val entries = listOf(
            "HP" to stats.hp, "Attack" to stats.attack, "Defense" to stats.defense,
            "Sp. Atk" to stats.spAttack, "Sp. Def" to stats.spDefense, "Speed" to stats.speed
        )
        entries.forEach { (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, modifier = Modifier.width(80.dp), style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(
                    progress = { value / 150f },
                    color = Color(0xFFE64A19),
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .height(8.dp)
                )
                Text("$value", modifier = Modifier.width(32.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun EvolutionTab(pokemon: Pokemon) {
    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 16.dp)) {
        if (pokemon.evolutionChain.size > 1) {
            item {
                Text("Evolution Chain", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
            }
            items(pokemon.evolutionChain.size - 1) { i ->
                EvolutionStepRow(pokemon.evolutionChain[i], pokemon.evolutionChain[i + 1])
                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            item { Text("${pokemon.name} does not evolve.", style = MaterialTheme.typography.bodyMedium) }
        }
        pokemon.megaEvolution?.let { mega ->
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Mega Evolution", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                SpecialFormRow(mega)
            }
        }
        pokemon.gigantamax?.let { gmax ->
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Gigantamax", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                SpecialFormRow(gmax)
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun EvolutionStepRow(from: com.example.pokedex.data.EvolutionStage, to: com.example.pokedex.data.EvolutionStage) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        EvolutionStageThumb(from.name, from.artworkUrl)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Text("→", style = MaterialTheme.typography.titleMedium)
            to.level?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        EvolutionStageThumb(to.name, to.artworkUrl)
    }
}

@Composable
private fun EvolutionStageThumb(name: String, artworkUrl: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = artworkUrl,
            contentDescription = name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(72.dp)
        )
        Text(name, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SpecialFormRow(form: SpecialForm) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = form.artworkUrl,
            contentDescription = form.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(88.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(form.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MovesTab(moves: List<MoveSummary>) {
    if (moves.isEmpty()) {
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(24.dp), contentAlignment = Alignment.Center) {
            Text("No level-up moves found.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 12.dp)) {
        item {
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)) {
                Text("Move", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                Text("Type", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                Text("Pow", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                Text("PP", modifier = Modifier.weight(0.6f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                Text("Acc", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            }
        }
        items(moves) { move ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(move.name, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium)
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(move.type.color.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(move.type.label, style = MaterialTheme.typography.labelSmall, color = move.type.color)
                }
                Text(move.power?.toString() ?: "—", modifier = Modifier.weight(0.8f), style = MaterialTheme.typography.bodyMedium)
                Text(move.pp?.toString() ?: "—", modifier = Modifier.weight(0.6f), style = MaterialTheme.typography.bodyMedium)
                Text(move.accuracy?.let { "$it%" } ?: "—", modifier = Modifier.weight(0.8f), style = MaterialTheme.typography.bodyMedium)
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
