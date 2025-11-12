package com.example.twitterclone.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class PrefsHelper {
    private static final String TAG = "PrefsHelper";
    private static final String PREFS_NAME = "TwitterClonePrefs";

    // Keys
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PROFILE_IMAGE = "profile_image";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public PrefsHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // Save login data
    public void saveLoginData(String token, int userId, String username, String email, String profileImage) {
        editor.putString(KEY_TOKEN, token);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();

        Log.d(TAG, "Login data saved - User ID: " + userId + ", Username: " + username);
    }

    // Get token
    public String getToken() {
        return prefs.getString(KEY_TOKEN, "");
    }

    // Get auth header (for API calls)
    public String getAuthHeader() {
        String token = getToken();
        if (token != null && !token.isEmpty()) {
            return "Bearer " + token;
        }
        return "";
    }

    // Get user ID
    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    // Get username
    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    // Get email
    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    // Get profile image
    public String getProfileImage() {
        return prefs.getString(KEY_PROFILE_IMAGE, "");
    }

    // Check if logged in
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Update profile image
    public void updateProfileImage(String profileImage) {
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.apply();
        Log.d(TAG, "Profile image updated");
    }

    // Update username
    public void updateUsername(String username) {
        editor.putString(KEY_USERNAME, username);
        editor.apply();
        Log.d(TAG, "Username updated: " + username);
    }

    // Clear all data (logout)
    public void clearLoginData() {
        editor.clear();
        editor.apply();
        Log.d(TAG, "Login data cleared");
    }

    // For debugging
    public void printAllData() {
        Log.d(TAG, "=== PrefsHelper Data ===");
        Log.d(TAG, "Token: " + getToken());
        Log.d(TAG, "User ID: " + getUserId());
        Log.d(TAG, "Username: " + getUsername());
        Log.d(TAG, "Email: " + getEmail());
        Log.d(TAG, "Profile Image: " + getProfileImage());
        Log.d(TAG, "Is Logged In: " + isLoggedIn());
    }
}
