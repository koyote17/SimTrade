package com.example.simtrade.data.models

import com.google.gson.annotations.SerializedName


data class CoinDetailsResponse(
    val id: String,
    val symbol: String,
    val name: String,
    @SerializedName("market_data")
    val marketData: MarketData,
    val description: Description,
    @SerializedName("image")
    val image: CoinImage,
    @SerializedName("market_cap_rank")
    val marketCapRank: Int? // Dodano marketCapRank
)

data class MarketData(
    @SerializedName("current_price")
    val currentPrice: Map<String, Double>,
    @SerializedName("market_cap")
    val marketCap: Map<String, Double>,
    @SerializedName("total_volume")
    val totalVolume: Map<String, Double>,
    @SerializedName("price_change_percentage_24h")
    val priceChangePercentage24h: Double?,
    @SerializedName("high_24h")
    val high24h: Map<String, Double>,
    @SerializedName("low_24h")
    val low24h: Map<String, Double>,
    @SerializedName("circulating_supply")
    val circulatingSupply: Double?, // Dodano circulatingSupply
    @SerializedName("ath")
    val allTimeHigh: Map<String, Double> // Dodano allTimeHigh
    )

data class Description(
    val en: String
)

data class CoinImage(
    val thumb: String,
    val small: String,
    val large: String
)