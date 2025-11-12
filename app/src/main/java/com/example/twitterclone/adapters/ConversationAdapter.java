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
import com.example.twitterclone.activities.ChatActivity;
import com.example.twitterclone.models.Conversation;
import com.example.twitterclone.utils.ServerManager;

import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {
    private static final String TAG = "ConversationAdapter";
    private List<Conversation> conversations;
    private Context context;
    private String baseUrl;

    public ConversationAdapter(Context context, List<Conversation> conversations) {
        this.context = context;
        this.conversations = conversations;

        // Get BASE URL from ServerManager
        ServerManager serverManager = ServerManager.getInstance(context);
        this.baseUrl = serverManager.getServerUrl();

        // Remove trailing slash if exists
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        Log.d(TAG, "ConversationAdapter initialized with BASE_URL: " + baseUrl);
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conversation = conversations.get(position);

        holder.usernameText.setText(conversation.getOther_user().getUsername());

        if (conversation.getLast_message() != null) {
            holder.lastMessageText.setText(conversation.getLast_message().getContent());
            holder.timeText.setText(formatTimestamp(conversation.getLast_message().getCreated_at()));
        }

        if (conversation.getUnread_count() > 0) {
            holder.unreadBadge.setVisibility(View.VISIBLE);
            holder.unreadBadge.setText(String.valueOf(conversation.getUnread_count()));
        } else {
            holder.unreadBadge.setVisibility(View.GONE);
        }

        // Load profile image with dynamic URL
        loadProfileImage(holder, conversation);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra("user_id", conversation.getOther_user().getId());
            intent.putExtra("username", conversation.getOther_user().getUsername());
            context.startActivity(intent);
        });
    }

    private void loadProfileImage(ConversationViewHolder holder, Conversation conversation) {
        String profileImageUrl = conversation.getOther_user().getProfileImage();


        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
            String fullUrl;
            if (profileImageUrl.startsWith("http")) {
                fullUrl = profileImageUrl;
            } else {
                // Remove leading slash if exists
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
            // Format: "2024-11-12T14:30:00" -> "14:30"
            return timestamp.replace("T", " ").substring(11, 16);
        } catch (Exception e) {
            Log.e(TAG, "Error formatting timestamp: " + e.getMessage());
            return timestamp;
        }
    }

    @Override
    public int getItemCount() {
        return conversations != null ? conversations.size() : 0;
    }

    public void updateConversations(List<Conversation> newConversations) {
        this.conversations = newConversations;
        notifyDataSetChanged();
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        TextView usernameText, lastMessageText, timeText, unreadBadge;

        public ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            usernameText = itemView.findViewById(R.id.usernameText);
            lastMessageText = itemView.findViewById(R.id.lastMessageText);
            timeText = itemView.findViewById(R.id.timeText);
            unreadBadge = itemView.findViewById(R.id.unreadBadge);
        }
    }
}
