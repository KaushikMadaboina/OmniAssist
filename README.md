# OmniAssist

Cross-platform Kotlin Multiplatform Mobile app with shared business logic and Compose Multiplatform UI.

## Modules

- `shared` - common business logic, data, and UI
- `androidApp` - Android application
- `iosApp` - iOS application (SwiftUI host)

## Build

### Android

- Open the project in Android Studio
- Run `androidApp` configuration

### iOS

- Run `pod install` in `iosApp`
- Open `iosApp/OmniAssist.xcodeproj` in Xcode
- Build and run on a simulator or device

## Notes

- SQLDelight provides shared storage
- Koin handles dependency injection
- StateFlow powers shared ViewModels
