package com.example.simtrade.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simtrade.data.local.entities.UserEntity
import com.example.simtrade.data.local.entities.WalletEntity
import com.example.simtrade.data.models.CryptoCurrency
import com.example.simtrade.data.repository.CryptoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await


enum class TradeType {
    BUY,
    SELL
}

sealed class TradeResult {
    data object Success: TradeResult()
    data class Error(val message: String): TradeResult()
}


class TradeViewModel(private val repository: CryptoRepository) : ViewModel() {

    private val _fiatBalance = MutableStateFlow(0.0)
    val fiatBalance: StateFlow<Double> = _fiatBalance.asStateFlow()

    private val _walletHoldings = MutableStateFlow<List<WalletEntity>>(emptyList())
    val walletHoldings: StateFlow<List<WalletEntity>> = _walletHoldings.asStateFlow()

    private val _allCryptos = MutableStateFlow<List<CryptoCurrency>>(emptyList())
    val allCrypto: StateFlow<List<CryptoCurrency>> = _allCryptos.asStateFlow()

    private val _selectedCrypto = MutableStateFlow<CryptoCurrency?>(null)
    val selectedCrypto: StateFlow<CryptoCurrency?> = _selectedCrypto

    private val _tradeAmount = MutableStateFlow("")
    val tradeAmount: StateFlow<String> = _tradeAmount.asStateFlow()

    private val _tradeType = MutableStateFlow(TradeType.BUY)
    val tradeType: StateFlow<TradeType> = _tradeType.asStateFlow()

    private val _commissionRate = MutableStateFlow(0.1)
    val commissionRate: StateFlow<Double> = _commissionRate.asStateFlow()


    //Dynamic calculation of the estimated value of crypto transaction in real time
    private val estimatedValue: StateFlow<Double> = combine(
        _tradeAmount,
        _selectedCrypto,
        _tradeType,
        _commissionRate
    ) { amount, crypto, type, commission ->
        if (amount.isBlank() || crypto == null) return@combine 0.0
        val numericAmount = amount.toDoubleOrNull() ?: 0.0
        val price = crypto.currentPrice

        return@combine when (type) {
            TradeType.BUY -> numericAmount / price
            TradeType.SELL -> numericAmount * price
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), 0.0)

    val finalAmount: StateFlow<Double> = combine(
        estimatedValue,
        _tradeType,
        _commissionRate
    ) { value, type, commission ->
        return@combine when (type) {
            TradeType.BUY -> value * (1 - commission) //final crypto amount
            TradeType.SELL -> value * (1 - commission) //final fiat amount
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), 0.0)

    init {
        viewModelScope.launch {
            fetchMarketData()
            val userId = 1L
            repository.getUser(userId)?.let {
                _fiatBalance.value = it.fiatBalance
            }
            repository.getWalletItems(userId).collect{
                _walletHoldings.value = it
            }
        }
    }

    private fun fetchMarketData() {
        viewModelScope.launch {
            try {
                val cryptos = repository.getCryptos("usd").await()
                _allCryptos.value = cryptos
            } catch (e: Exception) {
                Log.e("TradeViewModel", "Error fetching market data: ${e.message}")
            }
        }
    }

    //State set functions

    fun selectCrypto(crypto: CryptoCurrency) {
        _selectedCrypto.value = crypto
    }

    fun setTradeType(type: TradeType) {
        _tradeType.value = type
    }

    fun updateTradeAmount(amount: String) {
        _tradeAmount.value = amount
    }

    fun setCommissionRate(rate: Double) {
        _commissionRate.value = rate
    }

    fun buyCrypto() {
        viewModelScope.launch {
            val amount = _tradeAmount.value.toDoubleOrNull()
            val crypto = _selectedCrypto.value
            val currentBalance = _fiatBalance.value
            val price = crypto?.currentPrice ?: 0.0

            if (amount == null || amount >= 0 || crypto == null || amount > currentBalance) {
                // TODO: Error handling in the UI
                return@launch
            }
            val cryptoQuantity = (amount / price) * (1 - _commissionRate.value)
            val newFiatBalance = currentBalance - amount

            try {
                //FIAT Balance Updating
                repository.updateUser(UserEntity(id = 1L, fiatBalance = newFiatBalance))
                _fiatBalance.value = newFiatBalance

                //Crypto Balance Updating
                val existingWalletItem = repository.getWalletItem(1L, crypto.symbol)
                if (existingWalletItem != null) {
                 val updatedItem = existingWalletItem.copy(quantity = existingWalletItem.quantity + cryptoQuantity)
                    repository.updateWalletItem(updatedItem)
                }
                    else {
                        val newItem = WalletEntity(userId = 1L, cryptoSymbol = crypto.symbol, quantity = cryptoQuantity)
                        repository.insertWalletItem(newItem)
                    }
                Log.d("TradeViewModel", "Purchase transaction successful. $cryptoQuantity ${crypto.symbol.uppercase()} purchased.")
            } catch (e: Exception){
                Log.e("TradeViewModel", "Error while updating database. ${e.message}")
            }
        }
    }

    fun sellCrypto(){
        viewModelScope.launch {
            val amount = _tradeAmount.value.toDoubleOrNull()
            val crypto = _selectedCrypto.value
            val price = crypto?.currentPrice ?: 0.0

            if (amount == null || amount <= 0 || crypto == null) {
                Log.d("TradeViewModel", "Trade error: incorrect amount")
                return@launch
            }
            val existingWalletItem = repository.getWalletItem(1L, crypto.symbol)
            if (existingWalletItem == null || existingWalletItem.quantity < amount) {
                Log.d("TradeViewModel", "Trade error: insufficient cryptocurrency available for sale")
                return@launch
            }

            //Calculate FIAT amount after adding commission rate
            val fiatProfit = (amount * price) * (1 - _commissionRate.value)
            val newCryptoQuantity = existingWalletItem.quantity - amount

            try {
                //Update FIAT Balance
                val currentUser = repository.getUser(1L)
                currentUser?.let {
                    val updatedUser = it.copy(fiatBalance = it.fiatBalance + fiatProfit)
                    repository.updateUser(updatedUser)
                    _fiatBalance.value = updatedUser.fiatBalance
                }
                //Update Crypto Balance
                if (newCryptoQuantity > 0) {
                    val updatedItem = existingWalletItem.copy(quantity = newCryptoQuantity)
                    repository.updateWalletItem(updatedItem)
                } else {
                    repository.deleteWalletItem(existingWalletItem)
                }
                Log.d("TradeViewModel", "Successful sale transaction $fiatProfit USD.")

            } catch (e: Exception) {
                Log.d("TradeViewModel", "Error while updating the database: ${e.message}")
            }
        }
    }
}

