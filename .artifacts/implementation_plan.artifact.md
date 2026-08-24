# Implementation Plan - Firebase Authentication Integration

Integrate Firebase Authentication to allow users to create accounts and log in, replacing the current hardcoded credentials.

## User Review Required

> [!IMPORTANT]
> - **google-services.json**: You MUST download this file from your Firebase Console and place it in the `app/` directory of your project. The app will not build or run without it once the plugin is added.
> - **Firebase Console Setup**: You must enable "Email/Password" authentication in your Firebase Project's Auth section.

## Proposed Changes

### [Component] Project Configuration
#### [MODIFY] [libs.versions.toml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/gradle/libs.versions.toml)
- Add versions for Firebase BoM, Auth, and Google Services plugin.
- Add library definitions for Firebase Auth and BoM.
- Add plugin definition for `com.google.gms.google-services`.

#### [MODIFY] [build.gradle.kts (Project)](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/build.gradle.kts)
- Add the Google Services plugin to the `plugins` block.

#### [MODIFY] [build.gradle.kts (App)](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/build.gradle.kts)
- Apply the `com.google.gms.google-services` plugin.
- Add dependencies for Firebase BoM and Firebase Auth.

### [Component] Authentication UI & Logic
#### [NEW] [RegisterActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/RegisterActivity.kt)
- Activity to handle user registration using `FirebaseAuth.createUserWithEmailAndPassword`.
- Success: Navigate to `HomeActivity`.
- Failure: Show error message.

#### [NEW] [activity_register.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/activity_register.xml)
- Layout for registration (Email, Password, Confirm Password, Register Button).

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/MainActivity.kt)
- Replace hardcoded logic with `FirebaseAuth.signInWithEmailAndPassword`.
- Add an `onStart` check to see if a user is already logged in (`auth.currentUser != null`) and skip to `HomeActivity`.
- Add listener for the "Sign Up" text to navigate to `RegisterActivity`.

#### [MODIFY] [activity_main.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/activity_main.xml)
- Give an ID to the "Sign Up" TextView (e.g., `signUpText`) to make it clickable.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/AndroidManifest.xml)
- Declare `RegisterActivity`.

## Verification Plan

### Automated Tests
- Run `./gradlew assembleDebug` to ensure all dependencies and plugins are correctly configured.

### Manual Verification
1.  **Registration**: Open the app, click "Sign Up", enter a new email/password, and verify you are redirected to `HomeActivity`.
2.  **Login**: Logout (if implemented) or clear app data, enter registered credentials, and verify login works.
3.  **Persistence**: Close and reopen the app; verify it skips the login screen if already logged in.
4.  **Error Handling**: Try logging in with wrong credentials or registering an existing email to verify Toast messages appear.
