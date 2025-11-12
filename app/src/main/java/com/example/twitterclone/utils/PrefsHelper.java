package com.example.twitterclone.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class PrefsHelper {
    private static final String TAG = "PrefsHelper";
    private static final String PREFS_NAME = "TwitterClonePrefs";

    // Keys - ✅ FIXED: Consistent naming
    private static final String KEY_TOKEN = "token";  // ✅ Changed from "auth_token"
    private static final String KEY_USER_ID = "userId";  // ✅ Changed from "user_id"
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PROFILE_IMAGE = "profileImage";  // ✅ Changed from "profile_image"
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences prefs;

    public PrefsHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Save login data
    public void saveLoginData(String token, int userId, String username, String email, String profileImage) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);  // ✅ Use KEY_TOKEN constant
        editor.putInt(KEY_USER_ID, userId);  // ✅ Use KEY_USER_ID constant
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);  // ✅ Set logged in status
        editor.apply();

        Log.d(TAG, "✅ Login data saved:");
        Log.d(TAG, "Token: " + token);
        Log.d(TAG, "User ID: " + userId);
        Log.d(TAG, "Username: " + username);
    }

    // Get token
    public String getToken() {
        String token = prefs.getString(KEY_TOKEN, "");
        Log.d(TAG, "Retrieved token: " + (token.isEmpty() ? "EMPTY" : token.substring(0, Math.min(20, token.length())) + "..."));
        return token;
    }

    // Get auth header (for API calls)
    public String getAuthHeader() {
        String token = getToken();
        if (token != null && !token.isEmpty()) {
            String header = "Bearer " + token;
            Log.d(TAG, "Auth header: " + header.substring(0, Math.min(30, header.length())) + "...");
            return header;
        }
        Log.e(TAG, "❌ Token is empty! User not logged in?");
        return "";
    }

    // Get user ID
    public int getUserId() {
        int userId = prefs.getInt(KEY_USER_ID, -1);
        Log.d(TAG, "Retrieved User ID: " + userId);
        return userId;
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
        boolean loggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false);
        Log.d(TAG, "Is logged in: " + loggedIn);
        return loggedIn;
    }

    // Update profile image
    public void updateProfileImage(String profileImage) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.apply();
        Log.d(TAG, "Profile image updated: " + profileImage);
    }

    // Update username
    public void updateUsername(String username) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USERNAME, username);
        editor.apply();
        Log.d(TAG, "Username updated: " + username);
    }

    // Clear all data (logout)
    public void clearLoginData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
        Log.d(TAG, "✅ Login data cleared");
    }

    // For debugging
    public void printAllData() {
        Log.d(TAG, "=== PrefsHelper Data ===");
        Log.d(TAG, "Token: " + (getToken().isEmpty() ? "EMPTY" : getToken().substring(0, Math.min(20, getToken().length())) + "..."));
        Log.d(TAG, "User ID: " + getUserId());
        Log.d(TAG, "Username: " + getUsername());
        Log.d(TAG, "Email: " + getEmail());
        Log.d(TAG, "Profile Image: " + getProfileImage());
        Log.d(TAG, "Is Logged In: " + isLoggedIn());
        Log.d(TAG, "=====================");
    }
}
