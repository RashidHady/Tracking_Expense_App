# Expense Tracker

Expense Tracker is a native Android (Java) application for recording income and expenses,
viewing totals and transaction history, capturing a transaction location, and reading daily
financial tips and motivation.

## Implemented features

- Email/password sign-up and login
- Firebase Authentication when a Firebase project is connected
- Local SQLite storage for users and transactions
- Add, view, search, filter, edit, and delete transactions
- Dashboard totals for income, expenses, and balance
- GPS/network coordinate capture with runtime permission handling
- Daily motivation from the DummyJSON Quotes Web API with daily cache and offline fallback
- Daily financial tips with manual refresh
- Bottom navigation, a dashboard navigation menu, and logout

## Connect Firebase

The source code and dependencies are already configured for Firebase Authentication. The remaining
configuration file is specific to your own Firebase project:

1. Create or open a project in the [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with package name `com.example.expenseapp`.
3. Download `google-services.json` and place it at `app/google-services.json`.
4. In Firebase Console, open **Authentication → Sign-in method** and enable
   **Email/Password**.
5. Sync Gradle and run the app again.

When that file is present, the build automatically applies the Google Services plugin and login,
sign-up, and logout use Firebase Authentication. Without it, the app stays runnable in local
SQLite account mode for offline development.

## Build

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
