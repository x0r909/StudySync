# StudySync

Collaborative Kanban board for study groups. Create groups, invite members, manage tasks on a shared board, and get notified when you're assigned work.

## Features

- **Authentication** — Email/password sign-up and Google Sign-In (Firebase Auth + reCAPTCHA)
- **Study groups** — Create groups, join via invite code, manage members and admins
- **Kanban board** — Per-group columns and tasks with assignee, priority, deadline, and attachments
- **Profile** — Display name and avatar (Firebase Storage)
- **Push notifications** — FCM alerts when a task is assigned to you (Cloud Functions)

## Tech Stack

| Layer | Technologies |
|-------|--------------|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Architecture | MVVM, Repository pattern, Use cases |
| DI | Hilt |
| Backend | Firebase Auth, Firestore, Storage, Cloud Messaging |
| Serverless | Firebase Cloud Functions (Node.js 22) |
| Async | Kotlin Coroutines, Flow |
| Images | Coil |

**Requirements:** Android 10+ (API 29), compile SDK 35

## Project Structure

```
app/src/main/java/com/augiearistitosudiarto/studysync/
├── core/           # Navigation, shared UI components, theme, utilities
├── data/           # Models, repositories, Firebase data sources
├── domain/         # Use cases
├── di/             # Hilt modules
├── notification/   # FCM token sync and messaging service
└── ui/             # Screens and ViewModels (auth, group, board, task, profile)

functions/          # Cloud Functions (task-assignment push notifications)
firestore.rules     # Firestore security rules
storage.rules       # Storage security rules
```

## Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Ladybug or newer recommended)
- JDK 11+
- A [Firebase project](https://console.firebase.google.com/) with:
  - Authentication (Email/Password + Google)
  - Cloud Firestore (region: `asia-southeast2`)
  - Cloud Storage
  - Cloud Messaging

### Android App

1. Clone the repository:

   ```bash
   git clone <repo-url>
   cd StudySync
   ```

2. Add `app/google-services.json` (not committed to git — contains API keys):

   - Firebase Console → Project settings → Your apps → Android → **Download google-services.json**
   - Save it as `app/google-services.json`
   - See `app/google-services.json.example` for the expected file structure

   If this file was ever committed publicly, rotate/restrict the API key in [Google Cloud Console](https://console.cloud.google.com/apis/credentials) before continuing.

3. Add the debug keystore (not committed to git):

   ```bash
   mkdir -p app/keystores
   keytool -genkeypair -v \
     -keystore app/keystores/studysync-debug.jks \
     -alias studysync-debug \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -storepass studysync -keypass studysync \
     -dname "CN=StudySync Debug"
   ```

   Debug builds use the signing config in `app/build.gradle.kts`. For release, configure your own keystore and signing credentials.

4. Open the project in Android Studio and run the `app` configuration on a device or emulator.

   ```bash
   ./gradlew :app:assembleDebug
   ```

### Firebase Backend

1. Install the [Firebase CLI](https://firebase.google.com/docs/cli) and log in:

   ```bash
   npm install -g firebase-tools
   firebase login
   ```

2. Link to the project (or update `.firebaserc` with your project ID):

   ```bash
   firebase use studysync-kanban-app
   ```

3. Deploy rules, indexes, and functions:

   ```bash
   firebase deploy --only firestore:rules,firestore:indexes,storage
   cd functions && npm install && cd ..
   firebase deploy --only functions
   ```

4. Enable Google Sign-In in Firebase Auth and add your app's SHA-1 fingerprint (from the debug keystore) in the Firebase console.

## Testing

```bash
# Unit tests
./gradlew :app:testDebugUnitTest

# Instrumented tests (requires device/emulator)
./gradlew :app:connectedDebugAndroidTest
```

## Firebase Data Model (overview)

```
users/{uid}                    # Public profile (display name, photo URL)
userPrivate/{uid}              # FCM token (owner read/write only)
inviteCodes/{code}             # Maps invite code → group ID
groups/{groupId}               # Group metadata, members, admins
groups/{groupId}/columns/{columnId}
groups/{groupId}/columns/{columnId}/tasks/{taskId}
```

Cloud Functions listen for task create/update events and send FCM notifications to the assignee.

## License

Private project — all rights reserved unless otherwise specified.
