package com.aa.android.pokedex.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.aa.android.pokedex.api.entity.PokemonDTO
import com.aa.android.pokedex.model.Type
import com.aa.android.pokedex.model.UiState
import com.aa.android.pokedex.viewmodel.DetailViewModel

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.pokemonDetail.observeAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                backgroundColor = MaterialTheme.colors.primary,
                title = { Text("Pokémon Details") },
                navigationIcon = {
                    Button(onClick = onBack) {
                        Text("<-Back")
                    }
                }
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colors.background
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error loading Pokémon details.\nPlease try again later.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.onBackground
                        )
                    }
                }
                is UiState.Ready -> {
                    PokemonDetailContent(pokemon = state.data)
                }
                null -> {}
            }
        }
    }
}

@Composable
fun PokemonDetailContent(pokemon: PokemonDTO) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Pokemon Image (Dream World SVG preferred, fallback to default front sprite)
        val imageUrl = pokemon.sprites.other.dreamWorldSprite.defaultFront
            ?: pokemon.sprites.defaultFront

        AsyncImage(
            model = imageUrl,
            contentDescription = pokemon.name,
            modifier = Modifier
                .size(200.dp)
                .padding(8.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Name
        Text(
            text = pokemon.name.capitalize(Locale.current),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colors.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Types row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            pokemon.types.sortedBy { it.slot }.forEach { typeSlot ->
                val typeName = typeSlot.type.name
                val typeColor = try {
                    Type.getColor(typeName.uppercase())
                } catch (e: Exception) {
                    Color.Gray
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(typeColor)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = typeName.capitalize(Locale.current),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Height and Weight
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            InfoCard(label = "Height", value = formatHeight(pokemon.height))
            InfoCard(label = "Weight", value = formatWeight(pokemon.weight))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Stats section
        Text(
            text = "Base Stats",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colors.onBackground,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        pokemon.stats.forEach { stat ->
            StatBar(
                statName = stat.stat.name.replace("-", " ").capitalize(Locale.current),
                statValue = stat.baseStat
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun InfoCard(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = 2.dp,
        modifier = Modifier.width(140.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colors.onSurface
            )
        }
    }
}

@Composable
fun StatBar(statName: String, statValue: Int) {
    val maxStat = 255f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = statName,
            modifier = Modifier.width(120.dp),
            fontSize = 13.sp,
            color = MaterialTheme.colors.onBackground
        )
        Text(
            text = statValue.toString(),
            modifier = Modifier.width(36.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            color = MaterialTheme.colors.onBackground
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.LightGray.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (statValue / maxStat).coerceAtMost(1f))
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        when {
                            statValue < 50 -> Color(0xFFFF4444)
                            statValue < 90 -> Color(0xFFFFAA33)
                            statValue < 120 -> Color(0xFF77CC55)
                            else -> Color(0xFF22BB66)
                        }
                    )
            )
        }
    }
}

//convert to meters
fun formatHeight(decimeters: Int): String {
    val meters = decimeters / 10.0
    return "%.1f m".format(meters)
}

//convert to Kilos
fun formatWeight(hectograms: Int): String {
    val kg = hectograms / 10.0
    return "%.1f kg".format(kg)
}
