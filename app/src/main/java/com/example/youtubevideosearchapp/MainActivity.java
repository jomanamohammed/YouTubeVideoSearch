package com.example.youtubevideosearchapp;

import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.youtubevideosearchapp.adapter.VideoAdapter;
import com.example.youtubevideosearchapp.model.Video;
import com.example.youtubevideosearchapp.network.YouTubeApiClient;

import java.util.List;


public class MainActivity extends AppCompatActivity {

    private EditText etSearchQuery;
    private Button btnSearch;
    private ProgressBar progressBar;
    private TextView tvMessage;
    private VideoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        progressBar = findViewById(R.id.progressBar);
        tvMessage = findViewById(R.id.tvMessage);
        RecyclerView rvVideos = findViewById(R.id.rvVideos);

        adapter = new VideoAdapter();
        rvVideos.setLayoutManager(new LinearLayoutManager(this));
        rvVideos.setAdapter(adapter);

        // Task 1: Button triggers the search.
        btnSearch.setOnClickListener(v -> performSearch());

        // Task 1 (alternative): keyboard Search / Enter key triggers the search.
        etSearchQuery.setOnEditorActionListener((textView, actionId, event) -> {
            boolean isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE;
            boolean isEnterKey = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (isSearchAction || isEnterKey) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString().trim();

        // Task 5: empty-input handling — no request is sent.
        if (query.isEmpty()) {
            etSearchQuery.setError("Please enter a search term");
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            etSearchQuery.requestFocus();
            return;
        }

        hideKeyboard();

        // Task 4: show the loading indicator while data is being fetched.
        setLoading(true);
        tvMessage.setVisibility(View.GONE);

        // Task 2: send the request to the YouTube API (background thread inside the client).
        YouTubeApiClient.searchVideos(query, new YouTubeApiClient.Callback() {
            @Override
            public void onSuccess(List<Video> videos) {
                // Task 4: hide the loading indicator once results are displayed.
                setLoading(false);
                if (videos.isEmpty()) {
                    // Task 5: no-results handling.
                    adapter.setVideos(videos);
                    tvMessage.setText("No results found for \"" + query + "\"");
                    tvMessage.setVisibility(View.VISIBLE);
                } else {
                    tvMessage.setVisibility(View.GONE);
                    adapter.setVideos(videos);
                }
            }

            @Override
            public void onError(String message) {
                // Task 4 + 5: hide the indicator and show the error
                // (network failure, invalid/missing API key, ...).
                setLoading(false);
                adapter.setVideos(null);
                tvMessage.setText(message);
                tvMessage.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSearch.setEnabled(!isLoading);
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view == null) {
            view = etSearchQuery;
        }
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
