# Implementation Plan - Format Selection and Crash Resolution

Update the download flow to allow users to select specific video/audio qualities (144p to 4K, different FPS and formats) and resolve reported app crashes.

## User Review Required

> [!IMPORTANT]
> - I will add a "Fetch Formats" step after entering the URL. This is necessary because `yt-dlp` needs to query the server to know what qualities are available for that specific video.
> - The user will be able to pick from a list of available video and audio streams.
> - I will also address the `IllegalStateException` related to the `NavController` which is the likely cause of the crash.

## Proposed Changes

### UI Improvements

#### [MODIFY] [fragment_home.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/res/layout/fragment_home.xml)
- Add a "Fetch Formats" button.
- Add a `RecyclerView` or `Spinner` to display available formats.
- Group formats by Video (with resolution/FPS) and Audio.

### Logic Updates

#### [MODIFY] [HomeFragment.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/HomeFragment.kt)
- Implement `fetchFormats(url)` using `YoutubeDL.getInstance().getInfo(url)`.
- Create a data class/adapter to display formats clearly (e.g., "MP4 - 1080p 60fps").
- Update `startDownload` to include the `-f` (format) option based on user selection.

#### [MODIFY] [HomeActivity.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YtDlpDownloader/app/src/main/java/com/example/ytdlpdownloader/HomeActivity.kt)
- Refine `NavController` initialization to ensure it's retrieved after the fragment is properly attached.

### Crash Resolution

- Wrap potential crash points in `HomeActivity` and `HomeFragment` with better error handling and logging.
- Ensure all network/IO operations are strictly off the UI thread.

## Verification Plan

### Automated Tests
- Build project to ensure no syntax/compilation errors.

### Manual Verification
1.  Open the app and log in.
2.  Enter a YouTube URL and click "Fetch Formats".
3.  Verify that a list of qualities (e.g., 360p, 720p, 1080p, 4K) appears.
4.  Select a quality and click "Download".
5.  Check that the correct quality is downloaded.
6.  Verify that the app no longer crashes when navigating or fetching.
