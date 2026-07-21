# Implementation Plan - Login to Home Activity with Navigation Drawer

Implement a transition from the login screen (`MainActivity`) to a new `HomeActivity`. The `HomeActivity` will feature a navigation drawer accessible via a toggle in the toolbar.

## User Review Required

> [!IMPORTANT]
> The navigation drawer will be implemented using standard Android components (`DrawerLayout`, `NavigationView`, and `Toolbar`). The "3 dots" usually refers to an overflow menu, but the user requested it for opening the drawer. I will implement a standard hamburger icon toggle which is the conventional way to open a drawer, but I can also add an overflow menu if specifically needed.

## Proposed Changes

### [Component Name]

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/MainActivity.kt)
- Add a click listener to `loginBtn` to start `HomeActivity`.

#### [NEW] [HomeActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/HomeActivity.kt)
- Create a new activity class to handle the home screen and navigation drawer logic.

#### [NEW] [activity_home.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/activity_home.xml)
- Define the layout with `DrawerLayout` as the root.
- Include a `Toolbar` for the title and drawer toggle.
- Include a `NavigationView` for the drawer content.

#### [NEW] [nav_header.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/nav_header.xml)
- Create a simple header for the navigation drawer.

#### [NEW] [drawer_menu.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/menu/drawer_menu.xml)
- Define the items for the navigation drawer.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/AndroidManifest.xml)
- Register `HomeActivity`.

## Verification Plan

### Automated Tests
- Build the project to ensure no compilation errors.

### Manual Verification
- Deploy the app.
- Click "Login" and verify that `HomeActivity` opens.
- Verify that the navigation drawer opens when clicking the toggle or swiping from the left.
