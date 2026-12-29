package com.example.youtubevideosearchapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.youtubevideosearchapp.R;
import com.example.youtubevideosearchapp.model.Video;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;


public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private final List<Video> videoList = new ArrayList<>();

    public void setVideos(List<Video> videos) {
        videoList.clear();
        if (videos != null) {
            videoList.addAll(videos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Video video = videoList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(video.getTitle());
        holder.tvDescription.setText(video.getDescription());
        holder.tvChannelTitle.setText(video.getChannelTitle());
        holder.tvPublishTime.setText("Published: " + formatPublishTime(video.getPublishedAt()));

        // Load and cache the thumbnail image with Glide.
        Glide.with(context)
                .load(video.getThumbnailUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(holder.ivThumbnail);
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    /**
     * Formats the API's ISO-8601 time ({@code 2025-10-13T16:04:47Z})
     * into a readable date. Falls back to the raw value if parsing fails.
     */
    private static String formatPublishTime(String publishedAt) {
        if (publishedAt == null || publishedAt.isEmpty()) {
            return "Unknown date";
        }
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            input.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = input.parse(publishedAt);
            if (date == null) {
                return publishedAt;
            }
            SimpleDateFormat output = new SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.US);
            return output.format(date);
        } catch (Exception e) {
            return publishedAt;
        }
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {

        final ImageView ivThumbnail;
        final TextView tvTitle;
        final TextView tvDescription;
        final TextView tvChannelTitle;
        final TextView tvPublishTime;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvChannelTitle = itemView.findViewById(R.id.tvChannelTitle);
            tvPublishTime = itemView.findViewById(R.id.tvPublishTime);
        }
    }
}
