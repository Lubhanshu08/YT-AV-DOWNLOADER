# Implementation Plan - Dynamic Detailed Format List

Upgrade the simple format selection dropdown to a dynamic, detailed list using `RecyclerView`. This will provide users with more information about each quality option (size, codec, bitrate) in a modern card-based layout.

## User Review Required

> [!IMPORTANT]
> - I will replace the "Select Quality" dropdown with a full-screen or expanded `RecyclerView` that appears after fetching formats.
> - Formats will be grouped by type (Video + Audio, Video Only, Audio Only) to improve scannability.
> - Detailed info like **File Size**, **Video/Audio Codecs**, and **Bitrate** will be displayed if available from `yt-dlp`.

## Proposed Changes

### [Component] Home UI

#### [MODIFY] [fragment_home.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/fragment_home.xml)
- Remove `TextInputLayout` / `AutoCompleteTextView` for format selection.
- Add a `RecyclerView` with `android:id="@+id/formatRecyclerView"` to display the detailed list.
- Add a section header system (optional, within adapter) to group formats.

#### [NEW] [item_format.xml](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/res/layout/item_format.xml)
- A card-based layout for each format item.
- Elements:
    - Quality (e.g., 1080p, 4K)
    - File Extension icon (MP4, WebM, etc.)
    - Detailed Info: Codec (H.264, VP9), File Size (MB), FPS.
    - Type badge (Video+Audio, Audio Only).

---

### [Component] Home Logic

#### [NEW] [FormatAdapter.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/FormatAdapter.kt)
- `RecyclerView.Adapter` to bind `VideoFormat` data to the new layout.
- Handles selection state visually.
- Formats size from bytes to MB/GB for readability.

#### [MODIFY] [HomeFragment.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/HomeFragment.kt)
- Replace `ArrayAdapter` logic with `FormatAdapter`.
- Update `fetchFormats` to pass the raw `formats` list to the adapter.
- Implement a callback from the adapter to update `selectedFormatId` and enable the download button.

---

### [Component] Utilities

#### [MODIFY] [DownloadHistoryManager.kt](file:///C:/Users/Lubhanshu%20Bhardwaj/AndroidStudioProjects/YT-AV-DOWNLOADER/app/src/main/java/com/example/ytdlpdownloader/DownloadHistoryManager.kt) (optional)
- No changes needed here, but ensure `DownloadItem` can still be saved correctly.

## Verification Plan

### Automated Tests
- Build check to ensure `RecyclerView` and new adapter are correctly integrated.

### Manual Verification
1.  Enter a URL and click "Fetch Formats".
2.  Verify a detailed list appears with clear labels for resolution, size, and type.
3.  Tap a format and ensure it's visually highlighted.
4.  Click "Download" and verify the correct format is downloaded.
