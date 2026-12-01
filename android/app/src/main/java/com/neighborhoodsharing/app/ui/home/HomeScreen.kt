package com.neighborhoodsharing.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neighborhoodsharing.app.ui.theme.NeighborhoodSharingTheme

// Tymczasowy model danych na potrzeby widoku
data class PrzedmiotPreview(
    val id: Long,
    val nazwa: String,
    val kategoria: String,
    val wlasciciel: String,
    val dostepny: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Wszystkie") }

    val kategorie = listOf("Wszystkie", "Narzędzia", "Ogród", "Sport", "Elektronika")
    val przykladowePrzedmioty = listOf(
        PrzedmiotPreview(1, "Wiertarka udarowa Bosch", "Narzędzia", "Mieszkanie 12", true),
        PrzedmiotPreview(2, "Drabina aluminiowa 3m", "Narzędzia", "Mieszkanie 4B", true),
        PrzedmiotPreview(3, "Myjka ciśnieniowa Kärcher", "Ogród", "Mieszkanie 21", false),
        PrzedmiotPreview(4, "Bagażnik rowerowy na hak", "Sport", "Mieszkanie 8", true)
    )

    // Filtrowanie lokalne na sucho (docelowo zrobi to backend przez ?q=&kategoria=)
    val przefiltrowane = przykladowePrzedmioty.filter { item ->
        val pasujeKategoria = selectedCategory == "Wszystkie" || item.kategoria == selectedCategory
        val pasujeTekst = item.nazwa.contains(searchQuery, ignoreCase = true)
        pasujeKategoria && pasujeTekst
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Sąsiedzki Sprzęt", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Osiedle",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Nawigacja do dodawania przedmiotu */ }) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj przedmiot")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Pasek wyszukiwania
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Szukaj sprzętu (np. wiertarka)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Pasek kategorii (słownik KATEGORIA)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(kategorie) { kategoria ->
                    FilterChip(
                        selected = selectedCategory == kategoria,
                        onClick = { selectedCategory = kategoria },
                        label = { Text(kategoria) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Lista przedmiotów
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(przefiltrowane, key = { it.id }) { przedmiot ->
                    PrzedmiotCard(przedmiot)
                }
            }
        }
    }
}

@Composable
fun PrzedmiotCard(przedmiot: PrzedmiotPreview) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Placeholder na miniaturkę zdjęcia (docelowo GET /pliki/{id})
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = przedmiot.nazwa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${przedmiot.kategoria} • ${przedmiot.wlasciciel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AssistChip(
                onClick = { },
                label = {
                    Text(if (przedmiot.dostepny) "Wolny" else "Zajęty")
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    NeighborhoodSharingTheme {
        HomeScreen()
    }
}
