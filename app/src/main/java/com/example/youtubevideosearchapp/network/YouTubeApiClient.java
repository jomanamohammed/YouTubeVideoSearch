package com.example.youtubevideosearchapp.network;

import android.os.Handler;
import android.os.Looper;
import android.text.Html;

import com.example.youtubevideosearchapp.model.Video;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class YouTubeApiClient {

    /** API key provided with the assignment. */
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    private static final String BASE_URL =
            "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video";

    /** Number of results requested with every search. */
    private static final int MAX_RESULTS = 10;

    /** Callbacks are always delivered on the main thread. */
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess(List<Video> videos);

        void onError(String message);
    }


    public static void searchVideos(final String query, final Callback callback) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                String encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name());
                String urlString = BASE_URL
                        + "&q=" + encodedQuery
                        + "&maxResults=" + MAX_RESULTS
                        + "&key=" + API_KEY;

                URL url = new URL(urlString);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    String response = readStream(connection.getInputStream());
                    List<Video> videos = parseResponse(response);
                    MAIN_HANDLER.post(() -> callback.onSuccess(videos));
                } else {
                    // e.g. HTTP 400/403: invalid or missing API key, quota exceeded...
                    String errorBody = readStream(connection.getErrorStream());
                    String message = parseErrorMessage(errorBody, responseCode);
                    MAIN_HANDLER.post(() -> callback.onError(message));
                }
            } catch (IOException e) {
                MAIN_HANDLER.post(() -> callback.onError(
                        "Network error. Please check your internet connection."));
            } catch (Exception e) {
                String detail = e.getMessage() != null ? e.getMessage() : "Unknown error";
                MAIN_HANDLER.post(() -> callback.onError("Something went wrong: " + detail));
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }


    private static List<Video> parseResponse(String response) throws Exception {
        List<Video> videos = new ArrayList<>();
        JSONObject root = new JSONObject(response);
        JSONArray items = root.optJSONArray("items");
        if (items == null) {
            return videos;
        }

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) {
                continue;
            }
            JSONObject id = item.optJSONObject("id");
            String videoId = id != null ? id.optString("videoId") : "";
            if (videoId.isEmpty()) {
                continue; // keep only actual videos
            }
            JSONObject snippet = item.optJSONObject("snippet");
            if (snippet == null) {
                continue;
            }

            String title = decodeHtml(snippet.optString("title"));
            String description = decodeHtml(snippet.optString("description"));
            String channelTitle = decodeHtml(snippet.optString("channelTitle"));
            String publishedAt = snippet.optString("publishedAt");
            String thumbnailUrl = pickThumbnailUrl(snippet.optJSONObject("thumbnails"));

            videos.add(new Video(videoId, title, description, channelTitle, publishedAt, thumbnailUrl));
        }
        return videos;
    }

    private static String pickThumbnailUrl(JSONObject thumbnails) {
        if (thumbnails == null) {
            return "";
        }
        // Prefer the high quality thumbnail, then medium, then default.
        String[] sizes = {"high", "medium", "default"};
        for (String size : sizes) {
            JSONObject thumb = thumbnails.optJSONObject(size);
            if (thumb != null) {
                String url = thumb.optString("url");
                if (!url.isEmpty()) {
                    return url;
                }
            }
        }
        return "";
    }


    private static String parseErrorMessage(String errorBody, int responseCode) {
        try {
            JSONObject root = new JSONObject(errorBody);
            JSONObject error = root.optJSONObject("error");
            if (error != null) {
                String message = error.optString("message");
                if (!message.isEmpty()) {
                    return "YouTube API error: " + message;
                }
            }
        } catch (Exception ignored) {
            // fall through to the generic message below
        }
        return "YouTube API error (HTTP " + responseCode
                + "). Please check the API key and your connection.";
    }


    private static String decodeHtml(String text) {
        if (text == null) {
            return "";
        }
        return Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT).toString().trim();
    }

    private static String readStream(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }
}
