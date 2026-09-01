# Implementation Plan - Monetization & Support Features

Implement a "Pro Version" logic to gate high-quality downloads and add a "Support the Developer" section in settings.

## User Review Required

> [!IMPORTANT]
> - **Payment Integration**: Since this app cannot use Google Play Billing, the "Upgrade to Pro" will be a manual process or a link to a payment page. For this implementation, I will provide a "Simulated Pro" toggle for testing and a link to your support page.
> - **Pro Gating**: I will gate resolutions above 1080p (e.g., 1440p, 4K, 8K) behind the Pro status.

## Proposed Changes

### [Component] Data Layer
#### [NEW] [PreferenceUtils.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/PreferenceUtils.kt)
- Utility to store and retrieve `isPro` status using `SharedPreferences`.

### [Component] Settings UI
#### [MODIFY] [fragment_settings.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/fragment_settings.xml)
- Add a "Pro Membership" card showing current status.
- Add a "Support the Developer" section with buttons for "Buy Me a Coffee" and "PayPal".

#### [MODIFY] [SettingsFragment.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/SettingsFragment.kt)
- Handle "Support" button clicks to open browser URLs.
- (Optional) Add a hidden way to toggle Pro for testing.

### [Component] Home & Format Selection
#### [MODIFY] [FormatAdapter.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/FormatAdapter.kt)
- Add a "Pro" icon/badge to formats with resolution > 1080p.
- Pass the `isPro` status to the adapter to dim/disable Pro formats or show the badge.

#### [MODIFY] [HomeFragment.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/HomeFragment.kt)
- Check `PreferenceUtils.isPro` when a format is selected.
- If a Pro format is selected by a non-pro user, show a "Go Pro" dialog instead of allowing the selection.

## Verification Plan

### Automated Tests
- Build check to ensure no issues with `SharedPreferences` or URL intents.

### Manual Verification
1.  **Support Links**: Tap "Buy Me a Coffee" and verify it opens the browser.
2.  **Pro Gating**: Try to select a 4K video as a non-pro user; verify a dialog appears.
3.  **Upgrade**: Simulate becoming Pro and verify 4K downloads are now allowed.
