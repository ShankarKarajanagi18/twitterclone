package com.example.twitterclone.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.twitterclone.R;
import com.example.twitterclone.adapters.CommentAdapter;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Comment;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.utils.PrefsHelper;
import com.example.twitterclone.utils.ServerManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TweetDetailActivity extends AppCompatActivity {
    private static final String TAG = "TweetDetailActivity";

    private TextView usernameText, handleText, contentText, timeText;
    private ImageView profileImage, tweetImage;
    private RecyclerView commentsRecycler;
    private EditText commentInput;
    private ImageView sendButton;

    private PrefsHelper prefsHelper;
    private ServerManager serverManager;
    private String baseUrl;
    private int tweetId;
    private List<Comment> comments = new ArrayList<>();
    private CommentAdapter commentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tweet_detail);

        prefsHelper = new PrefsHelper(this);
        serverManager = ServerManager.getInstance(this);
        baseUrl = serverManager.getServerUrl();
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        tweetId = getIntent().getIntExtra("tweet_id", 0);

        initViews();
        loadTweetDetails();
        loadComments();
    }

    private void initViews() {
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        profileImage = findViewById(R.id.profileImage);
        usernameText = findViewById(R.id.usernameText);
        handleText = findViewById(R.id.handleText);
        contentText = findViewById(R.id.contentText);
        timeText = findViewById(R.id.timeText);
        tweetImage = findViewById(R.id.tweetImage);
        commentsRecycler = findViewById(R.id.commentsRecycler);
        commentInput = findViewById(R.id.commentInput);
        sendButton = findViewById(R.id.sendButton);

        // ✅ FIXED: Changed constructor order to (Context, List)
        commentAdapter = new CommentAdapter(this, comments);
        commentsRecycler.setLayoutManager(new LinearLayoutManager(this));
        commentsRecycler.setAdapter(commentAdapter);

        sendButton.setOnClickListener(v -> postComment());
    }

    private void loadTweetDetails() {
        RetrofitClient.getApiService().getTweet(tweetId)
                .enqueue(new Callback<Tweet>() {
                    @Override
                    public void onResponse(Call<Tweet> call, Response<Tweet> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            displayTweet(response.body());
                        }
                    }

                    @Override
                    public void onFailure(Call<Tweet> call, Throwable t) {
                        Toast.makeText(TweetDetailActivity.this, "Failed to load tweet", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayTweet(Tweet tweet) {
        usernameText.setText(tweet.getUser().getUsername());
        handleText.setText("@" + tweet.getUser().getUsername());
        contentText.setText(tweet.getContent());

        // ✅ FIXED: Changed from getCreated_at() to getCreatedAt()
        timeText.setText(formatTimestamp(tweet.getCreatedAt()));

        // Load profile image with dynamic URL
        loadProfileImage(tweet);

        // Load tweet image with dynamic URL
        loadTweetImage(tweet);
    }

    private void loadProfileImage(Tweet tweet) {
        if (tweet.getUser() == null) return;

        // ✅ FIXED: Changed from getProfile_image() to getProfileImage()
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

            Glide.with(this)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.ic_profile_placeholder)
                    .circleCrop()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(profileImage);
        } else {
            profileImage.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }

    private void loadTweetImage(Tweet tweet) {
        // ✅ FIXED: Changed from getImage_url() to getImageUrl()
        String imageUrl = tweet.getImageUrl();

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

            Log.d(TAG, "Loading tweet image from: " + fullUrl);

            tweetImage.setVisibility(android.view.View.VISIBLE);
            Glide.with(this)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_error)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(tweetImage);
        } else {
            tweetImage.setVisibility(android.view.View.GONE);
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

    private void loadComments() {
        RetrofitClient.getApiService().getComments(tweetId)
                .enqueue(new Callback<List<Comment>>() {
                    @Override
                    public void onResponse(Call<List<Comment>> call, Response<List<Comment>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            comments.clear();
                            comments.addAll(response.body());
                            commentAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Comment>> call, Throwable t) {
                        Log.e(TAG, "Failed to load comments: " + t.getMessage());
                    }
                });
    }

    private void postComment() {
        String content = commentInput.getText().toString().trim();

        if (content.isEmpty()) {
            Toast.makeText(this, "Comment cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> commentData = new HashMap<>();
        commentData.put("content", content);

        RetrofitClient.getApiService().postComment(tweetId, commentData, prefsHelper.getAuthHeader())
                .enqueue(new Callback<Comment>() {
                    @Override
                    public void onResponse(Call<Comment> call, Response<Comment> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            comments.add(0, response.body());
                            commentAdapter.notifyItemInserted(0);
                            commentsRecycler.scrollToPosition(0);
                            commentInput.setText("");
                            Toast.makeText(TweetDetailActivity.this, "Comment posted!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(TweetDetailActivity.this, "Failed to post comment", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Comment> call, Throwable t) {
                        Toast.makeText(TweetDetailActivity.this, "Failed to post comment", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error posting comment: " + t.getMessage());
                    }
                });
    }
}
