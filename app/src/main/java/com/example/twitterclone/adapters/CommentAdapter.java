package com.example.twitterclone.adapters;

import android.content.Context;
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
import com.example.twitterclone.models.Comment;
import com.example.twitterclone.utils.ServerManager;

import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {
    private static final String TAG = "CommentAdapter";
    private List<Comment> comments;
    private Context context;
    private String baseUrl;

    public CommentAdapter(Context context, List<Comment> comments) {
        this.context = context;
        this.comments = comments;

        // Get BASE URL from ServerManager
        ServerManager serverManager = ServerManager.getInstance(context);
        this.baseUrl = serverManager.getServerUrl();

        // Remove trailing slash if exists
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        Log.d(TAG, "CommentAdapter initialized with BASE_URL: " + baseUrl);
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = comments.get(position);

        holder.usernameText.setText(comment.getUser().getUsername());
        holder.contentText.setText(comment.getContent());
        holder.timeText.setText(formatTimestamp(comment.getCreated_at()));

        // Load profile image with dynamic URL
        loadProfileImage(holder, comment);
    }

    private void loadProfileImage(CommentViewHolder holder, Comment comment) {
        if (comment.getUser() == null) {
            holder.profileImage.setImageResource(R.drawable.ic_profile_placeholder);
            return;
        }

        String profileImageUrl = comment.getUser().getProfileImage(); // ✅ Changed from getProfile_image()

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

    private String formatTimestamp(String timestamp) {
        if (timestamp == null) return "";
        try {
            // Format: "2024-11-12T14:30:00" -> "2024-11-12 14:30"
            return timestamp.replace("T", " ").substring(0, 16);
        } catch (Exception e) {
            Log.e(TAG, "Error formatting timestamp: " + e.getMessage());
            return timestamp;
        }
    }

    @Override
    public int getItemCount() {
        return comments != null ? comments.size() : 0;
    }

    public void updateComments(List<Comment> newComments) {
        this.comments = newComments;
        notifyDataSetChanged();
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        TextView usernameText, contentText, timeText;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            usernameText = itemView.findViewById(R.id.usernameText);
            contentText = itemView.findViewById(R.id.contentText);
            timeText = itemView.findViewById(R.id.timeText);
        }
    }
}
