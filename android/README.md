# Writeup Miner Android App

Native Android application for browsing security writeups with built-in paywall bypass.

## Features

- 📱 Material 3 Design
- 🔓 Automatic Medium paywall bypass via Freedium
- 🔍 Full-text search
- 🏷️ Tag-based filtering
- 👤 Author tracking
- 📊 Statistics
- 🌙 Dark/Light theme
- 💾 Offline reading
- 🔄 Pull to refresh
- 📱 Responsive layouts (Phone, Tablet, Foldable)

## Technical Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **Database**: Room (SQLite)
- **Networking**: Retrofit + OkHttp
- **Async**: Coroutines + Flow
- **DI**: Hilt
- **Navigation**: Compose Navigation
- **Image Loading**: Coil

## Minimum Requirements

- Android 14+ (API 34)
- 50MB storage
- Internet connection for fetching

## Build

```bash
./gradlew assembleRelease
```

APK will be in: `app/build/outputs/apk/release/`

## UI/UX Features

### Home Screen
- Material 3 cards for articles
- Infinite scroll with pagination
- Pull-to-refresh
- Quick filters (chips)
- Search bar with suggestions

### Article Detail
- WebView with Freedium bypass
- Reading progress indicator
- Share functionality
- Bookmark/Save
- Related articles

### Search
- Real-time search
- Filter by: tags, author, source, date
- Recent searches
- Search suggestions

### Settings
- Theme selection (System/Light/Dark)
- Sync frequency
- Notification preferences
- Clear cache
- About

## Architecture

```
app/
├── data/
│   ├── local/          # Room database
│   ├── remote/         # API calls
│   └── repository/     # Data layer
├── domain/
│   ├── model/          # Domain models
│   └── usecase/        # Business logic
└── presentation/
    ├── home/           # Home screen
    ├── detail/         # Article detail
    ├── search/         # Search screen
    └── settings/       # Settings
```
