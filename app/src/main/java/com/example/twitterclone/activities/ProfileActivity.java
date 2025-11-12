package com.example.twitterclone.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.twitterclone.R;
import com.example.twitterclone.adapters.TweetAdapter;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.models.User;
import com.example.twitterclone.utils.PrefsHelper;
import com.example.twitterclone.utils.ServerManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String TAG = "ProfileActivity";

    private ImageView profileImage;
    private TextView usernameText, handleText, bioText;
    private TextView followingCount, followersCount, tweetsCount;
    private Button followButton, editProfileButton;
    private RecyclerView tweetsRecyclerView;

    private PrefsHelper prefsHelper;  // ✅ Changed from SharedPrefsHelper
    private ServerManager serverManager;
    private String baseUrl;
    private int userId;
    private boolean isOwnProfile;
    private TweetAdapter tweetAdapter;
    private List<Tweet> tweets = new ArrayList<>();
    private String currentProfileImageUrl = null;
    private boolean isFollowing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefsHelper = new PrefsHelper(this);  // ✅ Changed from SharedPrefsHelper
        serverManager = ServerManager.getInstance(this);
        baseUrl = serverManager.getServerUrl();
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        userId = getIntent().getIntExtra("userId", prefsHelper.getUserId());  // ✅ Changed from "user_id"
        isOwnProfile = (userId == prefsHelper.getUserId());

        initViews();
        setupRecyclerView();
        loadUserProfile();
        loadUserTweets();
    }

    private void initViews() {
        profileImage = findViewById(R.id.profileImage);
        usernameText = findViewById(R.id.usernameText);
        handleText = findViewById(R.id.handleText);
        bioText = findViewById(R.id.bioText);
        followingCount = findViewById(R.id.followingCount);
        followersCount = findViewById(R.id.followersCount);
        followButton = findViewById(R.id.followButton);
        editProfileButton = findViewById(R.id.editProfileButton);
        tweetsRecyclerView = findViewById(R.id.tweetsRecyclerView);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        if (isOwnProfile) {
            followButton.setVisibility(View.GONE);
            editProfileButton.setVisibility(View.VISIBLE);
            editProfileButton.setText("Edit profile");
            editProfileButton.setOnClickListener(v -> openImagePicker());
            profileImage.setOnClickListener(v -> showFullScreenImage());
        } else {
            followButton.setVisibility(View.VISIBLE);
            editProfileButton.setVisibility(View.GONE);
            followButton.setOnClickListener(v -> toggleFollow());
            profileImage.setOnClickListener(v -> showFullScreenImage());
        }
    }

    private void showFullScreenImage() {
        if (currentProfileImageUrl != null && !currentProfileImageUrl.isEmpty()) {
            try {
                String fullUrl;
                if (currentProfileImageUrl.startsWith("http")) {
                    fullUrl = currentProfileImageUrl;
                } else {
                    if (currentProfileImageUrl.startsWith("/")) {
                        currentProfileImageUrl = currentProfileImageUrl.substring(1);
                    }
                    fullUrl = baseUrl + "/" + currentProfileImageUrl;
                }

                Intent intent = new Intent(this, FullScreenImageActivity.class);
                intent.putExtra("imageUrl", fullUrl);  // ✅ Changed from "image_url"
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Error opening image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error opening fullscreen image", e);
            }
        } else {
            Toast.makeText(this, "No profile photo available", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayUserProfile(User user) {
        usernameText.setText(user.getUsername());
        handleText.setText("@" + user.getUsername());

        TextView headerUsernameText = findViewById(R.id.headerUsernameText);
        TextView headerPostsCount = findViewById(R.id.headerPostsCount);

        headerUsernameText.setText(user.getUsername());
        headerPostsCount.setText(user.getTweetCount() + " posts");

        String bio = user.getBio();
        if (bio != null && !bio.isEmpty()) {
            bioText.setText(bio);
            bioText.setVisibility(View.VISIBLE);
        } else {
            bioText.setVisibility(View.GONE);
        }

        followingCount.setText(formatStat(user.getFollowingCount(), "Following"));
        followersCount.setText(formatStat(user.getFollowerCount(), "Followers"));

        // Load profile image
        currentProfileImageUrl = user.getProfileImage();
        loadProfileImage(user.getProfileImage());
    }

    private void loadProfileImage(String profileImageUrl) {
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

    private android.text.SpannableString formatStat(int count, String label) {
        String text = count + " " + label;
        android.text.SpannableString spannableString = new android.text.SpannableString(text);
        spannableString.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                0, String.valueOf(count).length(), 0);
        spannableString.setSpan(new android.text.style.ForegroundColorSpan(0xFFFFFFFF),
                0, String.valueOf(count).length(), 0);
        spannableString.setSpan(new android.text.style.ForegroundColorSpan(0xFF71767B),
                String.valueOf(count).length(), text.length(), 0);
        return spannableString;
    }

    private void setupRecyclerView() {
        tweetAdapter = new TweetAdapter(this, tweets);
        tweetsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        tweetsRecyclerView.setAdapter(tweetAdapter);
    }

    private void loadUserProfile() {
        RetrofitClient.getApiService().getUser(userId)
                .enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            displayUserProfile(response.body());
                        } else {
                            Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error loading profile", t);
                    }
                });
    }

    private void loadUserTweets() {
        RetrofitClient.getApiService().getUserTweets(userId)
                .enqueue(new Callback<List<Tweet>>() {
                    @Override
                    public void onResponse(Call<List<Tweet>> call, Response<List<Tweet>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            tweets.clear();
                            tweets.addAll(response.body());
                            tweetAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Tweet>> call, Throwable t) {
                        Log.e(TAG, "Failed to load tweets: " + t.getMessage());
                    }
                });
    }

    private void toggleFollow() {
        if (isFollowing) {
            // Unfollow
            RetrofitClient.getApiService().unfollowUser(userId, prefsHelper.getAuthHeader())
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                            if (response.isSuccessful()) {
                                isFollowing = false;
                                followButton.setText("Follow");
                                followButton.setBackgroundColor(0xFF1D9BF0);
                                Toast.makeText(ProfileActivity.this, "Unfollowed", Toast.LENGTH_SHORT).show();
                                loadUserProfile();
                            } else {
                                Toast.makeText(ProfileActivity.this, "Failed to unfollow", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                            Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Follow
            RetrofitClient.getApiService().followUser(userId, prefsHelper.getAuthHeader())
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                            if (response.isSuccessful()) {
                                isFollowing = true;
                                followButton.setText("Following");
                                followButton.setBackgroundColor(0xFF2F3336);
                                Toast.makeText(ProfileActivity.this, "Followed!", Toast.LENGTH_SHORT).show();
                                loadUserProfile();
                            } else {
                                Toast.makeText(ProfileActivity.this, "Failed to follow", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                            Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                uploadProfileImage(imageUri);
            }
        }
    }

    private void uploadProfileImage(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            File file = new File(getCacheDir(), "profile_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", file.getName(), requestFile);

            RetrofitClient.getApiService().uploadProfileImage(imagePart, prefsHelper.getAuthHeader())
                    .enqueue(new Callback<Map<String, String>>() {
                        @Override
                        public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(ProfileActivity.this, "Profile photo updated!", Toast.LENGTH_SHORT).show();
                                loadUserProfile();
                            } else {
                                Toast.makeText(ProfileActivity.this, "Failed to upload", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, String>> call, Throwable t) {
                            Toast.makeText(ProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Upload error", t);
                        }
                    });

        } catch (IOException e) {
            Toast.makeText(this, "Failed to process image", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Image processing error", e);
        }
    }
}
