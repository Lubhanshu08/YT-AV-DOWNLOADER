# Implementation Plan - Dynamic 3D UI Upgrade

Transform the basic XML UI into a dynamic, immersive experience using sensor-driven 3D tilt effects, advanced glassmorphism, and fluid animations.

## User Review Required

> [!IMPORTANT]
> - The 3D tilt effect relies on the device's **Gyroscope** and **Accelerometer**. It will be most noticeable on physical devices; on emulators, the effect may be static unless sensors are simulated.
> - I will be adding a `TiltController` to handle sensor data. This requires registering/unregistering listeners in the Activity lifecycle.

## Proposed Changes

### [Component] UI Styling (Glassmorphism 2.0)

#### [MODIFY] [bg_glass_card.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/drawable/bg_glass_card.xml)
- Update with a subtle semi-transparent border to simulate a "glass edge".
- Add a gradient overlay to simulate light reflection.

#### [MODIFY] [bg_button.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/drawable/bg_button.xml)
- Add a "pressed" state with 3D-like indentation (slight scale down and shadow change).

---

### [Component] 3D Interaction Logic

#### [NEW] [TiltController.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/TiltController.kt)
- A utility class that uses `SensorManager` to listen to `Sensor.TYPE_ROTATION_VECTOR` or `Sensor.TYPE_ACCELEROMETER`.
- Provides a callback with `pitch` and `roll` values scaled for UI rotation.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/MainActivity.kt)
- Integrate `TiltController` to apply `rotationX` and `rotationY` to the `@+id/loginCard`.
- Add a subtle parallax effect to the background and title.

#### [MODIFY] [RegisterActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/RegisterActivity.kt)
- Integrate `TiltController` for the registration card.

---

### [Component] Layout & Motion

#### [MODIFY] [activity_main.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/activity_main.xml)
- Wrap the main content in a container that allows for 3D perspective (`android:cameraDistance`).
- Add secondary background elements (floating 3D blobs) that move in parallax.

## Verification Plan

### Automated Tests
- Build check to ensure no issues with sensor APIs.

### Manual Verification
1.  **3D Tilt**: Tilt the physical device and observe the login card rotating in 3D.
2.  **Parallax**: Ensure the background moves slower than the foreground card, creating a sense of depth.
3.  **Performance**: Monitor CPU usage to ensure sensor polling doesn't cause jank.
