# Healthcare — Doctor Booking & Consultation Android App

Complete Java + XML Android Studio project backed by Firebase Authentication and Cloud Firestore.

## Quick Setup in Android Studio
1. Extract `Healthcare-Android-App.zip` and open the `Healthcare/` folder in **Android Studio**.
2. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
3. Register an Android app with package name `com.example.healthcare`.
4. Download `google-services.json` and place it inside `Healthcare/app/google-services.json`.
5. In Firebase Console:
   - Enable **Authentication -> Sign-in method -> Email/Password**.
   - Create **Firestore Database -> Start in test mode**.
6. Click **Sync Project with Gradle Files**, connect an Android device via USB Debugging (or start an emulator), and click **Run**.

> Note: On first launch, `DatabaseSeeder.java` automatically populates Cloud Firestore's `doctors` collection with 6 doctors if the collection is empty.
