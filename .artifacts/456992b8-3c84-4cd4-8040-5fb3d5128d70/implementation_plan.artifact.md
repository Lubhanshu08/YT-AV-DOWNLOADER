# Fix Login Functionality and Add UI Feedback

Investigate and fix the login issues. This plan includes code improvements and troubleshooting steps for the user.

## User Review Required

> [!IMPORTANT]
> **Firebase Console Step**: Ensure you have enabled the **Email/Password** provider in your Firebase Console.
> 1. Go to **Authentication** > **Sign-in method**.
> 2. Click **Add new provider** and select **Email/Password**.
> 3. Enable it and click **Save**.
>
> Without this step, Firebase will reject all login and signup attempts.

## Proposed Changes

### Logic Improvements

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/MainActivity.kt)
- Add `.trim()` to the email input to prevent errors caused by accidental spaces.
- Show a `Toast` or visual feedback when the login process starts.

### UI Improvements

#### [MODIFY] [activity_main.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/activity_main.xml)
- Add a `ProgressBar` to provide visual feedback during the login/signup process.

#### [MODIFY] [SignUpActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/SignUpActivity.kt)
- Show the `ProgressBar` during registration.

## Verification Plan

### Manual Verification
1.  **Check Firebase Console**: Verify that Email/Password auth is enabled.
2.  **Sign Up First**: Create a new account using the **Sign Up** screen.
3.  **Login**: Try logging in with the newly created account.
4.  **Trim Test**: Try logging in with a trailing space in the email (e.g., `user@example.com `) to verify the fix.
