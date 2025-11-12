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
import com.example.twitterclone.models.User;
import com.example.twitterclone.utils.ServerManager;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private static final String TAG = "UserAdapter";
    private List<User> users;
    private Context context;
    private String baseUrl;

    public UserAdapter(Context context, List<User> users) {
        this.context = context;
        this.users = users;

        // Get BASE URL from ServerManager
        ServerManager serverManager = ServerManager.getInstance(context);
        this.baseUrl = serverManager.getServerUrl();

        // Remove trailing slash if exists
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        Log.d(TAG, "UserAdapter initialized with BASE_URL: " + baseUrl);
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);

        holder.usernameText.setText(user.getUsername());
        holder.handleText.setText("@" + user.getUsername());

        // Set bio
        if (user.getBio() != null && !user.getBio().isEmpty()) {
            holder.bioText.setText(user.getBio());
            holder.bioText.setVisibility(View.VISIBLE);
        } else {
            holder.bioText.setVisibility(View.GONE);
        }

        // Load profile image with dynamic URL
        loadProfileImage(holder, user);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProfileActivity.class);
            intent.putExtra("userId", user.getId()); // Changed from "user_id" to "userId"
            context.startActivity(intent);
        });
    }

    private void loadProfileImage(UserViewHolder holder, User user) {
        String profileImageUrl = user.getProfileImage(); // ✅ Changed from getProfile_image()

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

    @Override
    public int getItemCount() {
        return users != null ? users.size() : 0;
    }

    public void updateUsers(List<User> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        TextView usernameText, handleText, bioText;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            usernameText = itemView.findViewById(R.id.usernameText);
            handleText = itemView.findViewById(R.id.handleText);
            bioText = itemView.findViewById(R.id.bioText);
        }
    }
}
