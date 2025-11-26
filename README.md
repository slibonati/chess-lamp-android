# Chess-Lamp Android App

Native Android app to control chess-lamp themes and settings in real-time.

## Features

- 🎨 **Theme Selector** - Choose from 9 beautiful chess-themed color schemes
- 💡 **Brightness Controls** - Adjust brightness for your turn and opponent's turn
- 🌅 **Dimming Settings** - Enable/disable gradual dimming and adjust duration
- 📊 **Real-time Status** - See current colors, game status, and settings
- 🔄 **Auto-refresh** - Pull to refresh or manual refresh button

## Setup

### Prerequisites

1. **Android Studio** (Hedgehog | 2023.1.1 or later)
2. **Android SDK** (API 24+)
3. **Java 17** or later

### Installation

1. Open Android Studio
2. File → Open → Select `chess-lamp-android` directory
3. Wait for Gradle sync to complete
4. Update the API base URL in `ApiClient.kt`:
   ```kotlin
   private const val DEFAULT_BASE_URL = "http://YOUR_SERVER_IP:5000/"
   ```
   Replace `YOUR_SERVER_IP` with your chess-lamp server's IP address.

5. Build and run on an emulator or physical device

## Architecture

- **MVVM Pattern** - ViewModel handles business logic
- **Retrofit** - HTTP client for API calls
- **Coroutines** - Asynchronous operations
- **LiveData** - Reactive UI updates
- **Material Design** - Modern Android UI

## API Endpoints

The app connects to the chess-lamp Flask API:

- `GET /api/status` - Get current status
- `GET /api/themes` - List all available themes
- `POST /api/theme` - Set theme
- `POST /api/brightness` - Set brightness levels
- `POST /api/dimming` - Configure dimming settings

## Project Structure

```
app/src/main/
├── java/com/chesslamp/
│   ├── api/              # API client (Retrofit)
│   ├── models/           # Data models
│   └── ui/               # Activities, ViewModels, Adapters
└── res/
    ├── layout/           # XML layouts
    ├── values/           # Strings, colors, themes
    └── drawable/         # Icons and images
```

## Learning Resources

This app demonstrates:
- **Kotlin** - Modern Android development language
- **MVVM Architecture** - Separation of concerns
- **Retrofit** - REST API client
- **Coroutines** - Asynchronous programming
- **LiveData** - Observable data holders
- **RecyclerView** - Efficient list rendering
- **Material Design** - Google's design system

## Troubleshooting

### Connection Issues
- Ensure your device/emulator can reach the server IP
- Check that the chess-lamp API is running on port 5000
- Verify firewall settings allow connections

### Build Errors
- Sync Gradle: File → Sync Project with Gradle Files
- Invalidate caches: File → Invalidate Caches / Restart
- Clean build: Build → Clean Project

## Next Steps

- Add settings screen for server configuration
- Implement connection status indicator
- Add theme preview animations
- Save preferences locally
