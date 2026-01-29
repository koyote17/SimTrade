# SimTrade — short summary



What the app does now:

- Android app (debug) with UI built in Jetpack Compose.

- Features: cryptocurrency list, selection, simulated BUY/SELL orders, history and wallet.

- Trading logic: `app/src/main/java/com/example/simtrade/domain/usecase/TradeCryptoUseCase.kt` and `app/src/main/java/com/example/simtrade/data/repository/TradeRepository.kt`.

- Local storage: Room (`app/src/main/java/com/example/simtrade/data/local/AppDatabase.kt`).



Key files (exact paths):

- `app/src/main/java/com/example/simtrade/MainActivity.kt`

- `app/src/main/java/com/example/SimTradeApp.kt`

- `app/src/main/java/com/example/simtrade/presentation/navigation/AppNavGraph.kt`

- Screens: `app/src/main/java/com/example/simtrade/presentation/screens/` (e.g. `HomeScreen.kt`, `BuySellScreen.kt`)

- ViewModels: `app/src/main/java/com/example/simtrade/presentation/viewmodel/` (`TradeViewModel.kt`, `CryptoViewModel.kt`)

- API / network: `app/src/main/java/com/example/simtrade/data/remote/RetrofitInstance.kt` and `CoinApiService.kt`



Tech stack:

- Kotlin, Android (Jetpack Compose, Material3)

- Coroutines + Kotlin Flow

- Room (local database)

- Retrofit (REST API)

- Gradle Kotlin DSL



Status & short plans:

- Runs locally (dev mode). Main flows implemented: browsing, simulated trading, history.

- Short-term plans: add charts/statistics, expand tests,

Screenshots:

<div align="center">
  <table>
    <tr>
      <td><img src="https://github.com/user-attachments/assets/42ebc12e-6903-49fd-8a35-e3d123892d20" width="250"></td>
      <td><img src="https://github.com/user-attachments/assets/da7b6e33-a2f8-4706-a706-7aa9df60f7da" width="250"></td>
      <td><img src="https://github.com/user-attachments/assets/84a1f61a-79cf-4d04-95a3-15f8ba6ef055" width="250"></td>
    </tr>
  </table>
</div>
