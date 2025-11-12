package com.example.twitterclone.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

public class ServerManager {
    private static final String TAG = "ServerManager";
    private static final String PREFS_NAME = "ServerConfig";
    private static final String KEY_SERVER_IP = "server_ip";

    private static volatile ServerManager instance;
    private SharedPreferences prefs;

    private ServerManager(Context context) {
        if (context == null) {
            Log.e(TAG, "Context is null!");
            return;
        }
        try {
            prefs = context.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            Log.d(TAG, "ServerManager initialized");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing ServerManager: " + e.getMessage(), e);
        }
    }

    public static ServerManager getInstance(Context context) {
        if (instance == null) {
            synchronized (ServerManager.class) {
                if (instance == null) {
                    instance = new ServerManager(context);
                }
            }
        }
        return instance;
    }

    public String getServerIP() {
        try {
            if (prefs != null) {
                String savedIP = prefs.getString(KEY_SERVER_IP, null);
                if (savedIP != null && !savedIP.isEmpty()) {
                    // Clean IP - remove port if it exists
                    savedIP = savedIP.split(":")[0];
                    Log.d(TAG, "Retrieved IP: " + savedIP);
                    return savedIP;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting server IP: " + e.getMessage(), e);
        }
        return getDefaultIP();
    }

    public String getServerUrl() {
        String ip = getServerIP();
        String url = "http://" + ip + ":5000/";
        Log.d(TAG, "Generated URL: " + url);
        return url;
    }

    public void saveServerIP(String ip) {
        if (ip == null || ip.isEmpty()) {
            Log.e(TAG, "Invalid IP address");
            return;
        }

        // Clean up the IP
        ip = ip.replace("http://", "").replace("https://", "");
        ip = ip.replaceAll("/$", "");
        ip = ip.split(":")[0]; // Remove port if exists

        try {
            if (prefs != null) {
                prefs.edit().putString(KEY_SERVER_IP, ip).apply();
                Log.d(TAG, "Server IP saved: " + ip);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving server IP: " + e.getMessage(), e);
        }
    }

    public void reset() {
        try {
            if (prefs != null) {
                prefs.edit().clear().apply();
                Log.d(TAG, "Server settings reset");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error resetting: " + e.getMessage(), e);
        }
    }

    private String getDefaultIP() {
        return isEmulator() ? "10.0.2.2" : "192.168.1.16";
    }

    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk".equals(Build.PRODUCT);
    }
}
