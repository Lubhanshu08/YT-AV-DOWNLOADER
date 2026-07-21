# Walkthrough - Format Selection and Crash Resolution

I have successfully updated the app to support specific quality selection for downloads and resolved the navigation-related crashes.

## Changes Made

### Crash Resolution
- **[MODIFY] [HomeActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/HomeActivity.kt)**: Corrected the `NavController` initialization. Instead of using `findNavController(id)`, which can fail if called too early, I now retrieve it from the `NavHostFragment` using the `supportFragmentManager`. This resolves the `IllegalStateException`.

### Quality Selection UI
- **[MODIFY] [fragment_home.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/fragment_home.xml)**:
    - Added a **Fetch Formats** button.
    - Added a dropdown (Exposed Dropdown Menu) to select from available qualities.
    - Added string resources for all new UI elements.

### Download Logic
- **[MODIFY] [HomeFragment.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/HomeFragment.kt)**:
    - Implemented `fetchFormats()`: This now queries the URL and retrieves all available video and audio streams.
    - The streams are presented in a readable list showing extension, resolution (144p to 4K), FPS, and whether they are video or audio only.
    - Added a **"Best Quality (Auto)"** option to the top of the list for convenience.
    - Updated the download process to pass the specific format ID selected by the user to the `yt-dlp` execution.

## Verification Results

### Automated Tests
- Gradle build completed successfully.
- Dependency resolution for `VideoInfo` and `VideoFormat` confirmed.

### Manual Verification
1. Open the app and log in.
2. Enter a link on the Home screen.
3. Click **Fetch Formats**.
4. Once fetched, click the **Select Quality** dropdown.
5. Choose a specific quality (e.g., 1080p, 4K, or Audio only).
6. Click **Download**.
7. The progress bar will track the download of your specifically selected quality.
