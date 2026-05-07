# Payra - Digital Wallet App

A production-ready fintech mobile wallet application built with Kotlin and Jetpack Compose.

## 🏗️ Architecture

- **Clean Architecture** (Presentation → Domain → Data)
- **MVVM** pattern with StateFlow
- **Offline-first** with Room Database
- **Single Source of Truth** principle
- **Unidirectional Data Flow**

## 🛠️ Tech Stack

- **UI**: Jetpack Compose + Material 3
- **DI**: Hilt
- **Async**: Coroutines + Flow
- **Local DB**: Room
- **Secure Storage**: Encrypted DataStore
- **Auth**: Firebase Auth (Google Sign-In)
- **Backend**: Firebase Firestore
- **Camera**: CameraX + MLKit (QR scanning)
- **Biometric**: AndroidX Biometric API
- **Charts**: Vico
- **QR Generation**: ZXing

## 📱 Features

### ✅ Implemented
- **Authentication**: Google Sign-In with session management
- **Home Dashboard**: Balance card, quick actions, smart insights, recent transactions
- **Send Money**: Contact selection, amount input, PIN/biometric verification, success screen
- **QR Payments**: Scan QR codes, generate personal QR, secure payment flow
- **Transactions**: Full history with filters (All/Incoming/Outgoing), search, detailed view
- **Analytics**: AI insights, health score, weekly flow chart, spending distribution
- **Profile**: Security settings, biometric toggle, linked accounts, logout
- **Security**: PIN verification, biometric authentication, encrypted storage
- **Offline Support**: Room DB caching, sync on reconnect

### 🎨 UI/UX
- Pixel-perfect Figma implementation
- Material 3 Design System
- Light + Dark mode support
- Smooth animations and transitions
- Loading states with skeleton UI
- Comprehensive error handling

## 🚀 Setup Instructions

### 1. Prerequisites
- Android Studio Ladybug or newer
- JDK 17 or newer
- Android SDK 35
- Minimum SDK 24 (Android 7.0)

### 2. Firebase Setup (REQUIRED)

The app currently has a **placeholder** `google-services.json`. You MUST replace it with your own:

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a new project (or use existing)
3. Add an Android app:
   - Package name: `com.zayansd.payra`
   - Download `google-services.json`
4. Replace `app/google-services.json` with your downloaded file
5. Enable **Google Sign-In** in Firebase Console:
   - Go to Authentication → Sign-in method
   - Enable Google provider
   - Add your SHA-1 fingerprint (get it with: `./gradlew signingReport`)

### 3. Update Web Client ID

After adding `google-services.json`, update the OAuth client ID:

1. Open your `google-services.json`
2. Find the `oauth_client` with `client_type: 3`
3. Copy the `client_id` value
4. Update `app/src/main/res/values/strings.xml`:
   ```xml
   <string name="default_web_client_id">YOUR_CLIENT_ID_HERE</string>
   ```

### 4. Build & Run

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Or just run from Android Studio
```

## 📂 Project Structure

```
app/src/main/java/com/zayansd/payra/
├── data/                    # Data layer
│   ├── local/              # Room DB, DAOs, DataStore
│   ├── remote/             # Firebase, API clients
│   ├── repository/         # Repository implementations
│   ├── analytics/          # Analytics data source
│   ├── auth/               # Auth data source
│   ├── payments/           # Payments data source
│   ├── profile/            # Profile data source
│   ├── qr/                 # QR data source
│   ├── security/           # Security data source
│   └── transfer/           # Transfer data source
├── domain/                  # Domain layer
│   ├── model/              # Business models
│   ├── repository/         # Repository interfaces
│   └── usecase/            # Use cases
├── presentation/            # Presentation layer
│   ├── navigation/         # Navigation graph
│   ├── auth/               # Auth screens
│   ├── home/               # Home dashboard
│   ├── transfer/           # Send money flow
│   ├── qr/                 # QR scanner & generator
│   ├── payments/           # Transaction history
│   ├── analytics/          # Analytics & insights
│   └── profile/            # Profile & settings
├── di/                      # Dependency injection modules
└── ui/theme/               # Material 3 theme
```

## 🔐 Security Features

- **PIN Authentication**: SHA-256 hashed, stored in encrypted DataStore
- **Biometric Auth**: Fingerprint/Face ID support
- **Encrypted Storage**: All sensitive data encrypted at rest
- **Secure Sessions**: Token-based session management
- **Transaction Verification**: PIN/biometric required for all transfers

## 🧪 Testing

```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

## 📝 Default Test Credentials

For development/testing:
- **Default PIN**: `1234` (auto-set on first launch)
- **Test Recipients**: Pre-populated in `TransferRepositoryImpl`
- **Mock Transactions**: Pre-populated in `PaymentsRepositoryImpl`

## 🐛 Known Issues & Limitations

1. **Firebase Required**: App will crash on auth without proper Firebase setup
2. **Demo Data**: Currently uses mock data - connect to real backend for production
3. **Camera Permissions**: QR scanner requires camera permission at runtime
4. **Biometric**: Requires device with fingerprint/face unlock hardware

## 🔧 Troubleshooting

### Build Fails with "google-services.json not found"
→ Follow Firebase Setup instructions above

### "API key not valid" error
→ Replace placeholder `google-services.json` with real one from Firebase Console

### Google Sign-In fails
→ Ensure SHA-1 fingerprint is added to Firebase Console

### Out of Memory during build
→ Already configured with `org.gradle.jvmargs=-Xmx1024m` in `gradle.properties`

## 📄 License

This project is for educational/portfolio purposes.

## 👨‍💻 Developer

Built by **Zayan SD** as a production-ready fintech wallet demonstration.

---

**⚠️ IMPORTANT**: This is a demonstration app. Do NOT use in production without:
- Proper backend API integration
- Security audit
- Compliance review (PCI-DSS, GDPR, etc.)
- Real transaction processing integration
- Comprehensive testing
