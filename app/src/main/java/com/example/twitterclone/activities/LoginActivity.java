package com.example.twitterclone.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;  // ✅ ADD THIS
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.twitterclone.R;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.utils.PrefsHelper;  // ✅ CHANGED from SharedPrefsHelper

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";  // ✅ ADD THIS

    private EditText usernameInput, passwordInput;
    private Button loginButton;
    private TextView signupText;
    private PrefsHelper prefsHelper;  // ✅ CHANGED from SharedPrefsHelper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefsHelper = new PrefsHelper(this);  // ✅ CHANGED from SharedPrefsHelper

        // Check if already logged in
        if (prefsHelper.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        signupText = findViewById(R.id.signupText);

        loginButton.setOnClickListener(v -> login());

        signupText.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void login() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);

        RetrofitClient.getApiService().login(body).enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> responseData = response.body();

                    try {
                        // Get token
                        String token = (String) responseData.get("token");

                        // ✅ Get user_id correctly (handle both Double and Integer)
                        int userId = -1;
                        Object userIdObj = responseData.get("user_id");
                        if (userIdObj instanceof Double) {
                            userId = ((Double) userIdObj).intValue();
                        } else if (userIdObj instanceof Integer) {
                            userId = (Integer) userIdObj;
                        }

                        // Get other fields
                        String username = (String) responseData.get("username");
                        String email = (String) responseData.get("email");
                        String profileImage = (String) responseData.get("profile_image");

                        // ✅ Debug logs
                        Log.d(TAG, "=== Login Response ===");
                        Log.d(TAG, "Full response: " + responseData.toString());
                        Log.d(TAG, "Token: " + token);
                        Log.d(TAG, "User ID: " + userId);
                        Log.d(TAG, "Username: " + username);
                        Log.d(TAG, "Email: " + email);
                        Log.d(TAG, "Profile Image: " + profileImage);

                        // ✅ Check if user_id is valid
                        if (userId == -1) {
                            Toast.makeText(LoginActivity.this, "Error: User ID not received", Toast.LENGTH_LONG).show();
                            Log.e(TAG, "ERROR: user_id is -1");
                            return;
                        }

                        // Save login data
                        prefsHelper.saveLoginData(token, userId, username, email, profileImage);

                        // ✅ Verify data was saved
                        int savedUserId = prefsHelper.getUserId();
                        Log.d(TAG, "Saved User ID (verification): " + savedUserId);

                        if (savedUserId == -1) {
                            Toast.makeText(LoginActivity.this, "Error: Failed to save user data", Toast.LENGTH_LONG).show();
                            Log.e(TAG, "ERROR: Failed to save user ID to SharedPreferences");
                            return;
                        }

                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                        // Navigate to MainActivity
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();

                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing login response: " + e.getMessage(), e);
                        Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Login failed", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Login failed with code: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "Error body: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Login request failed: " + t.getMessage(), t);
            }
        });
    }
}
