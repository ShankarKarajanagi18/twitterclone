package com.example.twitterclone;

import android.app.Application;
import android.util.Log;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.utils.ServerManager;

public class MyApplication extends Application {
    private static final String TAG = "MyApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Application onCreate started");

        try {
            ServerManager serverManager = ServerManager.getInstance(this);
            if (serverManager != null) {
                String serverUrl = serverManager.getServerUrl();
                RetrofitClient.initialize(serverUrl);
                Log.d(TAG, "Initialized with server URL: " + serverUrl);
            } else {
                Log.e(TAG, "ServerManager is null");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in Application onCreate: " + e.getMessage(), e);
        }
    }
}
