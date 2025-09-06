package com.example.simtrade.presentation.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simtrade.presentation.viewmodel.CryptoViewModel
import com.example.simtrade.presentation.viewmodel.Result
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoDetailsScreen(
    coinId: String?,
    onNavigateBack: () -> Unit,
    viewModel: CryptoViewModel
) {
    val cryptoDetails by viewModel.cryptoDetails.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()

    LaunchedEffect(key1 = coinId) {
        if (coinId != null) {
            viewModel.fetchCryptoDetails(coinId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Coin Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            when (val result = cryptoDetails) {
                is Result.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(trackColor = MaterialTheme.colorScheme.primary)
                    }
                }
                is Result.Success -> {
                    val coin = result.data
                    val marketData = coin.marketData
                    val currentPrice = marketData.currentPrice[selectedCurrency] ?: 0.0
                    val priceChange24h = marketData.priceChangePercentage24h ?: 0.0
                    val high24h = marketData.high24h[selectedCurrency] ?: 0.0
                    val low24h = marketData.low24h[selectedCurrency] ?: 0.0
                    val marketCap = marketData.marketCap[selectedCurrency] ?: 0.0
                    val totalVolume = marketData.totalVolume[selectedCurrency] ?: 0.0
                    val allTimeHigh = marketData.allTimeHigh[selectedCurrency] ?: 0.0
                    val circulatingSupply = marketData.circulatingSupply ?: 0.0

                    // Nagłówek (Nazwa, Symbol, Cena, Zmiana 24h)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = coin.name,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = coin.symbol.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatCurrency(currentPrice, selectedCurrency),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val changeColor = if (priceChange24h >= 0) Color(0xFF388E3C) else MaterialTheme.colorScheme.error
                        Text(
                            text = "24h: ${String.format("%.2f", priceChange24h)}%",
                            color = changeColor,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    // Karta ze statystykami 24-godzinnymi i ogólnymi
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Market Statistics",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            StatRow(label = "High (24h):", value = formatCurrency(high24h, selectedCurrency))
                            StatRow(label = "Low (24h):", value = formatCurrency(low24h, selectedCurrency))
                            StatRow(label = "Market Cap:", value = formatCurrency(marketCap, selectedCurrency))
                            StatRow(label = "Market Cap Rank:", value = "#${coin.marketCapRank ?: "N/A"}")
                            StatRow(label = "Total Volume (24h):", value = formatCurrency(totalVolume, selectedCurrency))
                            StatRow(label = "All-Time High:", value = formatCurrency(allTimeHigh, selectedCurrency))
                            StatRow(label = "Circulating Supply:", value = "${formatNumber(circulatingSupply.toLong())} ${coin.symbol.uppercase()}")
                        }
                    }

                    // Sekcja formularzy kupna/sprzedaży (następny krok)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Buy / Sell",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                is Result.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Error loading data: ${result.message}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        Text(text = value, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

fun formatCurrency(amount: Double, currency: String): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US) // Domyślne formatowanie USD
    formatter.currency = java.util.Currency.getInstance(currency.uppercase())
    return formatter.format(amount)
}

fun formatNumber(number: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).format(number)
}