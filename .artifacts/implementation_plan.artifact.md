# Implementation Plan - Download History and Management

This plan outlines the implementation of a download history feature in the "Downloads" section. Due to compatibility issues with Room in this project's environment (AGP 9.3.0), I will use a JSON-based persistence strategy.

## User Review Required

> [!IMPORTANT]
> To "locate the file", the app will use `FileProvider` to share the file URI with a viewer app or open it directly.

## Proposed Changes

### [Component] Data Layer (JSON Persistence)
#### [NEW] [DownloadHistoryManager.kt](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/DownloadHistoryManager.kt)
- A singleton class to manage a list of `DownloadItem` objects.
- Methods: `addDownload()`, `getHistory()`, `removeDownload()`, `clearHistory()`.
- Persists data to a `downloads_history.json` file in internal storage.

#### [NEW] [DownloadItem.kt](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/DownloadItem.kt)
- Data class: `val title: String, val url: String, val filePath: String, val timestamp: Long`.

### [Component] Home Fragment
#### [MODIFY] [HomeFragment.kt](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/HomeFragment.kt)
- On successful download, call `DownloadHistoryManager.addDownload()`.

### [Component] Downloads Fragment
#### [MODIFY] [fragment_downloads.xml](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/fragment_downloads.xml)
- Add a `RecyclerView` for the list.
- Add a "Clear All" button.

#### [NEW] [item_download.xml](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/item_download.xml)
- Layout for individual history items.

#### [NEW] [DownloadsAdapter.kt](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/DownloadsAdapter.kt)
- Adapter for the history list.

#### [MODIFY] [DownloadsFragment.kt](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/DownloadsFragment.kt)
- Connect adapter to `DownloadHistoryManager`.
- Implement Locate/Open and Delete actions.

### [Component] Project Configuration
#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/AndroidManifest.xml)
- Add `FileProvider`.

#### [NEW] [file_paths.xml](file:///C:/Users/lubha/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/xml/file_paths.xml)
- Configure paths for `FileProvider`.

## Verification Plan
1. Download a video and verify it appears in history.
2. Tap "Locate" to open the file.
3. Delete an item and verify it's gone.
4. Clear history and verify it's empty.
