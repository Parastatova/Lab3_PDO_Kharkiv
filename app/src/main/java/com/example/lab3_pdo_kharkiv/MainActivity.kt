package com.example.lab3_pdo_kharkiv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. МОДЕЛЬ ДАНИХ
data class TouristPlace(
    val name: String,
    val description: String,
    val address: String,
    val imageRes: Int
)

// 2. ДАНІ ПРО ХАРКІВ
val kharkivPlaces = listOf(
    TouristPlace(
        "Держпром",
        "Перший радянський 13-поверховий хмарочос, пам'ятка архітектури в стилі конструктивізму. Один із символів Харкова. Саме із ним Monobank зробив скін до Дня Харкова",
        "майдан Свободи, 5",
        R.drawable.derzhprom_building
    ),
    TouristPlace(
        "Центральний Парк Розваг",
        "Сучасний парк розваг європейського рівня. Атракціони для будь-якого віку та рівня екстремальності, колесо огляду, канатна дорога та тематичні зони.",
        "вул. Сумська, 81",
        R.drawable.parkrozvag
    ),
    TouristPlace(
        "Дзеркальний струмінь",
        "Альтанка і фонтан у центрі міста, один із найвідоміших символів Харкова. Ввечері гарно підсвічується.",
        "вул. Сумська, 28/2",
        R.drawable.dzerkalnyi
    ),
    TouristPlace(
        "Стадіон «Металіст»",
        "Головна спортивна арена міста. Приймав матчі Євро-2012. Домашня арена харківського футболу. Місце народження дуже популярного гасла про прєзідєнта країни 404",
        "вул. Плеханівська, 65",
        R.drawable.metalist
    ),
    TouristPlace(
        "Харківська Опера (ХНАТОБ)",
        "Велична постмодерністська будівля. Один із найстаріших музичних театрів України і місце скейтерів)",
        "вул. Сумська, 25",
        R.drawable.opera
    ),
    TouristPlace(
        "Університет ім. В.Н. Каразіна",
        "Один із найстаріших університетів Східної Європи, заснований у 1804 році. Головний корпус на площі Свободи.",
        "майдан Свободи, 4",
        R.drawable.karazina
    ),
    TouristPlace(
        "Сад ім. Т.Г. Шевченка",
        "Міський парк у центрі. Пам'ятник Кобзарю, фонтани, заклад Кристал і знаменитий зоопарк.",
        "вул. Сумська, 35",
        R.drawable.shevchenka
    ),
    TouristPlace(
        "Харківський зоопарк",
        "Найстаріший зоопарк в Україні. Після реконструкції став одним із найкращих місць для знайомства з тваринами. Безкоштовний для відвідування",
        "вул. Сумська, 35",
        R.drawable.zoo
    ),
    TouristPlace(
        "ЛандауЦентр",
        "Інтерактивний музей науки при університеті Каразіна, де можна торкатися експонатів і проводити експерименти. А ліворуч стою я :)",
        "майдан Свободи, 6",
        R.drawable.nauka
    ),
    TouristPlace(
        "Саржин Яр",
        "Унікальна природна балка, ботанічна пам'ятка природи. Джерело мінеральної води, знаменитий бетонний навіс-грибок та загалом гарне місце для відпочинку активного, або ж пасивного.",
        "проспект Науки, 42",
        R.drawable.sarzhinyar
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TourApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TourApp(modifier: Modifier = Modifier) {
    var selectedPlace by remember { mutableStateOf<TouristPlace?>(null) }

    // Стан для закладок
    val favoritePlaces = remember { mutableStateListOf<String>() }

    BackHandler(enabled = selectedPlace != null) {
        selectedPlace = null
    }

    if (selectedPlace == null) {
        PlaceListScreen(
            places = kharkivPlaces,
            favoritePlaces = favoritePlaces,
            onPlaceClick = { place -> selectedPlace = place },
            onToggleFavorite = { name ->
                if (favoritePlaces.contains(name)) favoritePlaces.remove(name)
                else favoritePlaces.add(name)
            },
            modifier = modifier
        )
    } else {
        PlaceDetailScreen(
            place = selectedPlace!!,
            isFavorite = favoritePlaces.contains(selectedPlace!!.name),
            onBackClick = { selectedPlace = null },
            onToggleFavorite = {
                val name = selectedPlace!!.name
                if (favoritePlaces.contains(name)) favoritePlaces.remove(name)
                else favoritePlaces.add(name)
            },
            modifier = modifier
        )
    }
}

@Composable
fun PlaceListScreen(
    places: List<TouristPlace>,
    favoritePlaces: List<String>,
    onPlaceClick: (TouristPlace) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Стан для перемикача "Тільки обрані"
    var showFavoritesOnly by remember { mutableStateOf(false) }

    val displayedPlaces = if (showFavoritesOnly) {
        places.filter { favoritePlaces.contains(it.name) }
    } else {
        places
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Туристичний Харків",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // Перемикач фільтру
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Switch(
                    checked = showFavoritesOnly,
                    onCheckedChange = { showFavoritesOnly = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Тільки обрані")
            }
        }

        LazyColumn {
            items(displayedPlaces) { place ->
                PlaceItem(
                    place = place,
                    isFavorite = favoritePlaces.contains(place.name),
                    onClick = { onPlaceClick(place) },
                    onFavoriteClick = { onToggleFavorite(place.name) }
                )
            }
        }
    }
}

@Composable
fun PlaceItem(
    place: TouristPlace,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = place.imageRes),
                contentDescription = place.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = place.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            // Сердечко у списку
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Додати в обране",
                    tint = if (isFavorite) Color.Red else Color.Gray
                )
            }
        }
    }
}

@Composable
fun PlaceDetailScreen(
    place: TouristPlace,
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Image(
                painter = painterResource(id = place.imageRes),
                contentDescription = place.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Кнопка "Назад"
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Кнопка "Лайк" (поверх фото)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopEnd)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Додати в обране",
                    tint = if (isFavorite) Color.Red else Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = place.name,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Адреса",
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = place.address,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Інформація",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = place.description,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}