# Simplified Static Login Page

We have completely removed the dynamic 3D rendering and complex glassmorphism effects from the login and register screens in favor of a clean, static, high-performance UI.

## What changed
1. **Removed `TiltController`:** The gyroscope-based 3D rotation logic has been completely stripped out of `MainActivity.kt`, and the file `TiltController.kt` was deleted.
2. **Removed Blobs:** The floating parallax background blobs were removed from the layout files.
3. **Static Backgrounds:** The background of the Login and Register screens now strictly use `?attr/colorSurface` (your new Teal/Amber theme background), eliminating the old purple gradient.
4. **Solid Cards:** Replaced the heavy, multi-layered `layer-list` translucent glass effect in `bg_glass_card.xml` with a clean, solid color (`?attr/colorSurfaceVariant`) and a subtle outline that adapts to light/dark mode perfectly.

## How to test this
1. Build and run the app.
2. If you are already logged in, log out from the Settings tab.
3. Observe the new Login screen: it should be clean, solid, and flat.
4. Move your phone around: nothing should wobble or rotate.
5. Toggle Dark Mode (via Settings) and log out again to verify the static layout looks great in the dark theme as well.