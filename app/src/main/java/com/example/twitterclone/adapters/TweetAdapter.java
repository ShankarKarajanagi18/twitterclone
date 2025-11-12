package com.example.twitterclone.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.twitterclone.R;
import com.example.twitterclone.activities.FullScreenImageActivity;
import com.example.twitterclone.activities.ProfileActivity;
import com.example.twitterclone.activities.TweetDetailActivity;  // ✅ ADD THIS IMPORT
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.utils.PrefsHelper;
import com.example.twitterclone.utils.ServerManager;

import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TweetAdapter extends RecyclerView.Adapter<TweetAdapter.TweetViewHolder> {
    private static final String TAG = "TweetAdapter";
    private Context context;
    private List<Tweet> tweets;
    private PrefsHelper prefsHelper;
    private String baseUrl;

    public TweetAdapter(Context context, List<Tweet> tweets) {
        this.context = context;
        this.tweets = tweets;
        this.prefsHelper = new PrefsHelper(context);

        // Get BASE URL properly
        ServerManager serverManager = ServerManager.getInstance(context);
        this.baseUrl = serverManager.getServerUrl();

        // Remove trailing slash if exists
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        Log.d(TAG, "TweetAdapter initialized with BASE_URL: " + baseUrl);
    }

    @NonNull
    @Override
    public TweetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tweet, parent, false);
        return new TweetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TweetViewHolder holder, int position) {
        Tweet tweet = tweets.get(position);

        // Set text content
        holder.username.setText(tweet.getUser().getUsername());
        holder.content.setText(tweet.getContent());
        holder.likesCount.setText(String.valueOf(tweet.getLikesCount()));
        holder.commentsCount.setText(String.valueOf(tweet.getCommentsCount()));

        // Format timestamp
        if (tweet.getCreatedAt() != null) {
            holder.timestamp.setText(formatTimestamp(tweet.getCreatedAt()));
        }

        // Load profile image
        loadProfileImage(holder, tweet);

        // Load tweet image
        loadTweetImage(holder, tweet);

        // Set click listeners
        setupClickListeners(holder, tweet);
    }

    private void loadProfileImage(TweetViewHolder holder, Tweet tweet) {
        String profileImageUrl = tweet.getUser().getProfileImage();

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

    private void loadTweetImage(TweetViewHolder holder, Tweet tweet) {
        String imageUrl = tweet.getImageUrl();

        Log.d(TAG, "Tweet " + tweet.getId() + " - Image URL from API: " + imageUrl);

        if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.equals("null")) {
            String fullUrl;
            if (imageUrl.startsWith("http")) {
                fullUrl = imageUrl;
            } else {
                if (imageUrl.startsWith("/")) {
                    imageUrl = imageUrl.substring(1);
                }
                fullUrl = baseUrl + "/" + imageUrl;
            }

            Log.d(TAG, "Loading image from: " + fullUrl);

            holder.tweetImage.setVisibility(View.VISIBLE);

            Glide.with(context)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(holder.tweetImage);

            holder.tweetImage.setOnClickListener(v -> {
                Intent intent = new Intent(context, FullScreenImageActivity.class);
                intent.putExtra("imageUrl", fullUrl);
                context.startActivity(intent);
            });
        } else {
            holder.tweetImage.setVisibility(View.GONE);
        }
    }

    private void setupClickListeners(TweetViewHolder holder, Tweet tweet) {
        holder.profileImage.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProfileActivity.class);
            intent.putExtra("userId", tweet.getUser().getId());
            context.startActivity(intent);
        });

        holder.username.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProfileActivity.class);
            intent.putExtra("userId", tweet.getUser().getId());
            context.startActivity(intent);
        });

        holder.likeButton.setOnClickListener(v -> likeTweet(tweet, holder));

        // ✅ ADD COMMENT BUTTON CLICK LISTENER
        holder.commentButton.setOnClickListener(v -> {
            Log.d(TAG, "Comment button clicked for tweet ID: " + tweet.getId());
            Intent intent = new Intent(context, TweetDetailActivity.class);
            intent.putExtra("tweet_id", tweet.getId());
            context.startActivity(intent);
        });

        if (tweet.getUser().getId() == prefsHelper.getUserId()) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setOnClickListener(v -> deleteTweet(tweet, holder.getAdapterPosition()));
        } else {
            holder.deleteButton.setVisibility(View.GONE);
        }
    }


    // ✅ FIXED: Changed Callback<Void> to Callback<Map<String, String>>
    private void likeTweet(Tweet tweet, TweetViewHolder holder) {
        RetrofitClient.getApiService().likeTweet(tweet.getId(), prefsHelper.getAuthHeader())
                .enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                        if (response.isSuccessful()) {
                            tweet.setLikesCount(tweet.getLikesCount() + 1);
                            holder.likesCount.setText(String.valueOf(tweet.getLikesCount()));
                            Toast.makeText(context, "Liked!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed to like", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, String>> call, Throwable t) {
                        Toast.makeText(context, "Failed to like", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Like error: " + t.getMessage(), t);
                    }
                });
    }

    // ✅ FIXED: Changed Callback<Void> to Callback<Map<String, String>>
    private void deleteTweet(Tweet tweet, int position) {
        RetrofitClient.getApiService().deleteTweet(tweet.getId(), prefsHelper.getAuthHeader())
                .enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                        if (response.isSuccessful()) {
                            tweets.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(context, "Tweet deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, String>> call, Throwable t) {
                        Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Delete error: " + t.getMessage(), t);
                    }
                });
    }

    private String formatTimestamp(String timestamp) {
        try {
            return timestamp.replace("T", " ").substring(0, 16);
        } catch (Exception e) {
            return timestamp;
        }
    }

    @Override
    public int getItemCount() {
        return tweets != null ? tweets.size() : 0;
    }

    public void updateTweets(List<Tweet> newTweets) {
        this.tweets = newTweets;
        notifyDataSetChanged();
    }

    static class TweetViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage, tweetImage;
        TextView username, timestamp, content, likesCount, commentsCount;
        ImageView likeButton, commentButton, deleteButton;

        public TweetViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            tweetImage = itemView.findViewById(R.id.tweetImage);
            username = itemView.findViewById(R.id.username);
            timestamp = itemView.findViewById(R.id.timestamp);
            content = itemView.findViewById(R.id.content);
            likesCount = itemView.findViewById(R.id.likesCount);
            commentsCount = itemView.findViewById(R.id.commentsCount);
            likeButton = itemView.findViewById(R.id.likeButton);
            commentButton = itemView.findViewById(R.id.commentButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
