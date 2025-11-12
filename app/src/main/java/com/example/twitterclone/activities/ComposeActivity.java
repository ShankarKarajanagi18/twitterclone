package com.example.twitterclone.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.twitterclone.R;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.utils.SharedPrefsHelper;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComposeActivity extends AppCompatActivity {
    private EditText contentInput;
    private Button postButton, selectImageButton;
    private ImageView selectedImageView;
    private SharedPrefsHelper prefsHelper;
    private Uri selectedImageUri;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compose);

        prefsHelper = new SharedPrefsHelper(this);

        contentInput = findViewById(R.id.contentInput);
        postButton = findViewById(R.id.postButton);
        selectImageButton = findViewById(R.id.selectImageButton);
        selectedImageView = findViewById(R.id.selectedImageView);

        // Image picker launcher
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        selectedImageView.setImageURI(selectedImageUri);
                        selectedImageView.setVisibility(ImageView.VISIBLE);
                    }
                }
        );

        selectImageButton.setOnClickListener(v -> openImagePicker());

        postButton.setOnClickListener(v -> {
            String content = contentInput.getText().toString().trim();

            if (content.isEmpty()) {
                Toast.makeText(this, "Tweet cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedImageUri != null) {
                postTweetWithImage(content);
            } else {
                postTweet(content);
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void postTweetWithImage(String content) {
        try {
            File file = new File(getRealPathFromURI(selectedImageUri));
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", file.getName(), requestFile);
            RequestBody contentPart = RequestBody.create(MediaType.parse("text/plain"), content);

            RetrofitClient.getApiService().createTweetWithImage(contentPart, imagePart, prefsHelper.getAuthHeader())
                    .enqueue(new Callback<Tweet>() {
                        @Override
                        public void onResponse(Call<Tweet> call, Response<Tweet> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(ComposeActivity.this, "Tweet posted!", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(ComposeActivity.this, "Failed to post tweet", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Tweet> call, Throwable t) {
                            Toast.makeText(ComposeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void postTweet(String content) {
        // Existing post without image code
    }

    private String getRealPathFromURI(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        android.database.Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(column_index);
            cursor.close();
            return path;
        }
        return uri.getPath();
    }
}
