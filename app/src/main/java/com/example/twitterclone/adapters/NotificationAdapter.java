package com.example.twitterclone.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.twitterclone.R;
import com.example.twitterclone.activities.ProfileActivity;
import com.example.twitterclone.models.Notification;
import com.example.twitterclone.utils.ServerManager;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {
    private static final String TAG = "NotificationAdapter";
    private List<Notification> notifications;
    private Context context;
    private String baseUrl;

    public NotificationAdapter(Context context, List<Notification> notifications) {
        this.context = context;
        this.notifications = notifications;

        // Get BASE URL from ServerManager
        ServerManager serverManager = ServerManager.getInstance(context);
        this.baseUrl = serverManager.getServerUrl();

        // Remove trailing slash if exists
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        Log.d(TAG, "NotificationAdapter initialized with BASE_URL: " + baseUrl);
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notifications.get(position);

        // Load user profile image
        loadProfileImage(holder, notification);

        // Set notification text based on type
        String username = notification.getUser() != null ? notification.getUser().getUsername() : "Someone";
        String text = getNotificationText(notification.getType(), username);

        holder.notificationText.setText(text);
        holder.timeText.setText(formatTimestamp(notification.getCreated_at()));

        // Click to view profile
        holder.itemView.setOnClickListener(v -> {
            if (notification.getUser() != null) {
                Intent intent = new Intent(context, ProfileActivity.class);
                intent.putExtra("userId", notification.getUser().getId());
                context.startActivity(intent);
            }
        });
    }

    private void loadProfileImage(NotificationViewHolder holder, Notification notification) {
        if (notification.getUser() == null) {
            holder.profileImage.setImageResource(R.drawable.ic_profile_placeholder);
            return;
        }

        String profileImageUrl = notification.getUser().getProfileImage(); // ✅ Changed from getProfile_image()

        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
            String fullUrl;
            if (profileImageUrl.startsWith("http")) {
                fullUrl = profileImageUrl;
            } else {
                if (profileImageUrl.startsWith("/")) {
                    profileImageUrl = profileImageUrl.substring(1);
                }
                fullUrl = baseUrl + "/" + profileImageUrl;
            }

            Log.d(TAG, "Loading profile image from: " + fullUrl);

            Glide.with(context)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.ic_profile_placeholder)
                    .circleCrop()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(holder.profileImage);
        } else {
            holder.profileImage.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }

    private String getNotificationText(String type, String username) {
        if (type == null) return username + " interacted with you";

        switch (type) {
            case "like":
                return username + " liked your tweet";
            case "retweet":
                return username + " retweeted your tweet";
            case "follow":
                return username + " followed you";
            case "mention":
                return username + " mentioned you";
            case "comment":
                return username + " commented on your tweet";
            default:
                return username + " interacted with you";
        }
    }

    private String formatTimestamp(String timestamp) {
        if (timestamp == null) return "";
        try {
            // Calculate time ago
            return timestamp.replace("T", " ").substring(0, 16);
        } catch (Exception e) {
            Log.e(TAG, "Error formatting timestamp: " + e.getMessage());
            return timestamp;
        }
    }

    @Override
    public int getItemCount() {
        return notifications != null ? notifications.size() : 0;
    }

    public void updateNotifications(List<Notification> newNotifications) {
        this.notifications = newNotifications;
        notifyDataSetChanged();
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        TextView notificationText, timeText;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            notificationText = itemView.findViewById(R.id.notificationText);
            timeText = itemView.findViewById(R.id.timeText);
        }
    }
}
