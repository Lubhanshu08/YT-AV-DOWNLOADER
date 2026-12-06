# Simplify Login Page (Remove 3D Rendering & Fix Colors)

The user wants a simple, static login page, removing the 3D dynamic rendering (`TiltController`) and applying clean, static colors.

## Proposed Changes

### 1. Remove 3D Dynamic Rendering Logic
#### [MODIFY] `MainActivity.kt`
- Remove all references to `TiltController`.
- Remove the gyroscope/sensor logic that applies rotation and translation to the `loginCard`, `appTitle`, `blob1`, and `blob2`.

#### [DELETE] `TiltController.kt` (Optional but recommended)
- Since the 3D rendering is being removed entirely, we can safely delete `TiltController.kt` to clean up the codebase.

### 2. Simplify Login & Register UI
#### [MODIFY] `activity_main.xml`
- Remove the dynamic 3D visual elements if they are no longer desired (e.g., `blob1`, `blob2` parallax backgrounds), or simply leave them as static background elements. Let's keep the background gradient but remove the floating blobs for a cleaner, simpler look.
- Update the background gradient or colors to fit the new vibrant Teal/Amber theme (`?attr/colorSurface` or similar).

#### [MODIFY] `activity_register.xml`
- Apply the same static, clean design principles. Remove the floating blobs.

### 3. Cleanup Hardcoded UI Styling
#### [MODIFY] `bg_glass_card.xml` & `bg_input.xml` (if necessary)
- Ensure the background drawables used for the login cards and inputs look good without the 3D parallax effect, perhaps applying a solid standard Material card style instead of a translucent glassmorphism effect.

## Verification Plan
1. Run the app.
2. Verify the login screen is completely static when moving the device.
3. Verify the login and register screens have a clean, simple background that matches the app's theme.