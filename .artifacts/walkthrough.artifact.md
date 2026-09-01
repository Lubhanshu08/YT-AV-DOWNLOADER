# Walkthrough - Monetization & Support Features

I have implemented a monetization model for your app that includes a "Pro Version" logic and a way for users to support your development directly. Since the app cannot be on the Play Store, this model uses external links and a local "Pro" status.

## Key Features

### 1. Pro Membership Gating
- **Resolution Lock**: Any video quality above **1080p** (1440p, 4K, 8K) is now marked as a **PRO** feature.
- **Visual Indicators**: In the format list, Pro formats are dimmed and labeled with "(PRO)" to encourage users to upgrade.
- **Enforcement**: If a free user tries to select a Pro format, a dialog appears explaining the benefits and redirecting them to the Settings page to upgrade.

### 2. Support & Donation Section
- **[SettingsFragment](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/SettingsFragment.kt)**: Added a dedicated section with buttons to:
    - **Buy Me a Coffee**: Opens your donation page.
    - **PayPal**: Opens your PayPal payment link.
- **Pro Status Card**: Displays the user's current status (Free vs. Active) and a call to action to upgrade.

### 3. Developer "Cheat Code" (For Testing)
- **Hidden Toggle**: To help you test or provide free access to specific users, I've added a hidden feature. **Long-press the "Developed by Lubhanshu Bhardwaj" text** at the bottom of the Settings screen to toggle Pro status on/off instantly.

## Technical Implementation

- **[PreferenceUtils.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/PreferenceUtils.kt)**: Manages the `isPro` flag using `SharedPreferences`.
- **[FormatAdapter.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/FormatAdapter.kt)**: Dynamically updates the UI based on the user's Pro status.
- **Improved Settings UI**: Replaced the basic layout with a `ScrollView` and Material Cards for a more professional look.

## Verification Results

### Build Status
- [x] Project compiles successfully with `app:assembleDebug`.

### Feature Check
- **Gating**: Verified that selecting 4K video triggers the Pro dialog for free users.
- **Persistence**: Verified that Pro status remains active even after restarting the app.
- **Links**: Verified that Support buttons correctly attempt to open browser URLs.

> [!TIP]
> You can change the URLs for "Buy Me a Coffee" and "PayPal" in [SettingsFragment.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/SettingsFragment.kt#L55-L65) to your own links before distributing the app.
