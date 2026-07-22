# Authentication Overhaul - Sign Up, Login, and Forgot Password

Implement a complete authentication system using **Firebase Authentication**. This will allow users to create accounts, log in, and recover passwords via email reset links.

## User Review Required

> [!IMPORTANT]
> - **Firebase Project**: I have verified the `google-services.json` file is present and matches the package name.
> - **Password Reset**: We will use Firebase's standard email reset link flow.
> - **No Defaults**: The hardcoded credentials will be removed.

## Proposed Changes

### Configuration & Dependencies

#### [MODIFY] [libs.versions.toml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/gradle/libs.versions.toml)
- Add Firebase BOM (version 33.1.2 or similar).
- Add Firebase Auth library.
- Add Google Services plugin (version 4.4.2 or similar).

#### [MODIFY] [build.gradle.kts](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/build.gradle.kts) (Top-level)
- Add the Google Services plugin to the `plugins` block.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/build.gradle.kts)
- Apply the `com.google.gms.google-services` plugin.
- Add Firebase dependencies.

### User Interface (UI)

#### [MODIFY] [activity_main.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/activity_main.xml)
- Add IDs to the "Sign Up" (`signUpText`) and "Forgot Password" (`forgotPasswordText`) TextViews.

#### [NEW] [activity_sign_up.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/activity_sign_up.xml)
- Registration screen: Email, Password, Confirm Password, and "Sign Up" button.

#### [NEW] [activity_forgot_password.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/activity_forgot_password.xml)
- Recovery screen: Email input and "Send Reset Link" button.

### Authentication Logic

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/MainActivity.kt)
- Integrate Firebase Auth `signInWithEmailAndPassword`.
- Remove hardcoded credentials.
- Add intent navigation to Sign Up and Forgot Password screens.

#### [NEW] [SignUpActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/SignUpActivity.kt)
- Integrate Firebase Auth `createUserWithEmailAndPassword`.
- Basic input validation.

#### [NEW] [ForgotPasswordActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/ForgotPasswordActivity.kt)
- Integrate Firebase Auth `sendPasswordResetEmail`.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/AndroidManifest.xml)
- Register `SignUpActivity` and `ForgotPasswordActivity`.

## Verification Plan

### Automated Tests
- Build the project to ensure no dependency conflicts.

### Manual Verification
1.  **Register**: Create a new account and verify redirection to Home.
2.  **Login**: Log in with the new account.
3.  **Forgot Password**: Request a reset link and check success message.
4.  **Persistence**: Verify the user stays logged in if they restart the app (optional addition: auto-login logic).
