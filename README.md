# 🛒 Product Discovery App

A scalable, multi-modular Android application built with a focus on clean architecture, reactive programming, and functional error handling.

## 🏗 Architecture Overview
This project implements a **Clean Architecture** approach using a **Multi-Modular** structure. This ensures a strict separation of concerns and follows the repository pattern as required.

### 🧩 Modules
- **`:app`**: The entry point. Handles global Hilt configurations, navigation setup, and application-level initialization.
- **`:ui`**: Contains all Jetpack Compose screens, ViewModels, and UI components. Depends on `:repository`.
- **`:repository`**: The orchestration layer that implements the Repository Pattern, deciding between network and storage data.
- **`:network`**: Retrofit implementation and API services for fetching product data.
- **`:storage`**: Local caching logic and persistent data handling.
- **`:model`**: Pure Kotlin data classes (Domain Models) used across all modules.

### 🔄 State Management (MVI)
The UI layer follows the **Model-View-Intent (MVI)** pattern to ensure unidirectional data flow:
- **UiState**: A sealed interface representing the current screen state (Loading, Success, or Error).
- **UiAction**: Intentions sent from the UI to the ViewModel (e.g., `ProductClick`, `UpdateFilter`).
- **Destination**: SharedFlow-based side effects used for one-time events like navigation.

### 🏹 Functional Programming
Leveraging **Arrow-kt**, the repository layer returns `Either<Throwable, T>` types. This allows for elegant, functional handling of API successes and failures without traditional try-catch boilerplate.

---

## 🛠 Tech Stack
- **UI**: Jetpack Compose (Material 3).
- **Architecture**: MVVM/MVI with Clean Architecture.
- **Dependency Injection**: Hilt.
- **Networking**: Retrofit + Kotlinx Serialization.
- **Async**: Kotlin Coroutines & Flow.
- **Image Loading**: Coil 3.4.0.
- **Error Handling**: Arrow Core & Fx.

---

## ✨ Features Implemented

### 1. Home Screen
- **Clean UI**: Modern interface with a focus on usability.
- **Dynamic Category Filter**: Categories are extracted directly from the API response and populated into a filterable header.
- **Product List**: Displayed using a high-performance grid with modern card designs.
- **Conditional Stock Status**: Visual indicators that change color and text based on inventory levels:
    - 🟢 **Available**: Stock > 50.
    - 🟠 **Limited**: Stock 1-50.
    - 🔴 **Unavailable**: Stock 0.

### 2. Product Detail Screen
- **Image Carousel**: Implementation of `HorizontalPager` with a custom dot progress indicator.
- **Rich Details**: Comprehensive view showing brand, category, description, rating, and price with discount formatting.
- **Collapsing TopBar**: Uses `TopAppBarScrollBehavior` to maximize content space during scrolling.

---

## 🚀 Setup & Installation
1. **Clone the Repo**: `git clone <repository-url>`
2. **Android Studio**: Open the project in Android Studio Panda 4 | 2025.3.4 or newer.
3. **Gradle Sync**: Ensure you have an active internet connection to fetch dependencies defined in `libs.versions.toml`.
4. **Run**: Select the `:app` configuration and deploy to a device with API level 26+ (OREO).

## 🛠 Libraries Used
- **Retrofit**: Type-safe HTTP client for network requests.
- **Coil**: Image loading with OkHttp networking support.
- **Hilt**: Compile-time dependency injection.
- **Arrow**: Functional data types for error handling and repository logic.
- **Kotlinx Serialization**: Type-safe JSON parsing.
