# YouTube Video Search App

Android application for **Mobile App Development 2 — Assignment 2**.
The user enters a search query, the app calls the YouTube Data API v3,
and the results are displayed in a `RecyclerView` with thumbnail images.

## How the assignment requirements are implemented

| # | Requirement | Implementation |
|---|-------------|---------------|
| 1 | User input for search | `EditText` (`etSearchQuery`) + `Search` `Button` in `res/layout/activity_main.xml`; the keyboard Search/Enter key also starts the search (`MainActivity`) |
| 2 | Use the YouTube API | `network/YouTubeApiClient.java` builds the assignment URL template: `https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&q={query}&maxResults=10&key={api_key}` with `HttpURLConnection` on a background thread |
| 3 | Display results in RecyclerView | `adapter/VideoAdapter.java` + `res/layout/item_video.xml` show the video title, description, publish time, channel title, and the thumbnail image loaded with **Glide** |
| 4 | Loading feedback | `ProgressBar` is shown while fetching and hidden when results are displayed or an error occurs (`MainActivity.setLoading`) |
| 5 | Error handling | Empty input (field error + `Toast`, no request sent), network failure, invalid/missing API key (HTTP error body message is shown), and no-results are all handled with a message label and/or `Toast` |
| 6 | Optional filtering/sorting | Not implemented (this is the optional extra-credit part) |

Publish times are formatted from the API's ISO-8601 value (e.g. `Oct 13, 2025, 4:04 PM`),
and HTML entities returned by the API (e.g. `&amp;`) are decoded before display.

## Project structure

```
app/src/main/java/com/example/youtubevideosearchapp/
├── MainActivity.java            # UI, search trigger, loading & error states
├── model/Video.java             # video data returned from the API
├── adapter/VideoAdapter.java    # RecyclerView adapter (Glide thumbnails)
└── network/YouTubeApiClient.java# API call (HttpURLConnection) + JSON parsing
```

## Setup and run

1. Open this folder in **Android Studio** (`File > Open`) and let Gradle sync finish.
2. The YouTube API key from the assignment is set in
   `network/YouTubeApiClient.java` (`API_KEY` constant). Replace it there if needed.
3. Run the app on an emulator or a real device with an internet connection.
4. Type a query (e.g. `android studio tutorial`) and press **Search**.

Requirements: JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9 (wrapper included),
compileSdk/targetSdk 34, minSdk 24.

## Libraries used

- AndroidX AppCompat / Material / RecyclerView
- Glide 4.16.0 (image loading and caching)
- Built-in `HttpURLConnection` + `org.json` (networking and JSON parsing)

## Submission checklist

- [ ] Record a 3–5 minute walkthrough video: enter a query, show results, scroll the list,
      and demonstrate the empty-input and no-results/error behaviour. Upload it to Google
      Drive with a shareable link.
- [ ] Push this repository to a **public** GitHub repository (build folders and the local
      Gradle cache are already excluded via `.gitignore`).
