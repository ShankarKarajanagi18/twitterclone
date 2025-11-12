package com.example.twitterclone.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.twitterclone.R;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.utils.ServerManager;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServerSetupActivity extends AppCompatActivity {
    private static final String TAG = "ServerSetupActivity";

    private EditText serverIpInput;
    private Button testButton, continueButton, skipButton;
    private TextView statusText, infoText;
    private ProgressBar progressBar;
    private ServerManager serverManager;
    private boolean connectionSuccessful = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        try {
            setContentView(R.layout.activity_server_setup);

            if (!initializeViews()) {
                showErrorAndNavigate("Failed to load screen");
                return;
            }

            if (!setupServerManager()) {
                showErrorAndNavigate("Configuration error");
                return;
            }

        } catch (Exception e) {
            Log.e(TAG, "Fatal error in onCreate: " + e.getMessage(), e);
            showErrorAndNavigate("Startup error");
        }
    }

    private boolean initializeViews() {
        try {
            infoText = findViewById(R.id.infoText);
            serverIpInput = findViewById(R.id.serverIpInput);
            testButton = findViewById(R.id.testButton);
            progressBar = findViewById(R.id.progressBar);
            statusText = findViewById(R.id.statusText);
            continueButton = findViewById(R.id.continueButton);
            skipButton = findViewById(R.id.skipButton);

            return (infoText != null && serverIpInput != null && testButton != null &&
                    progressBar != null && statusText != null && continueButton != null && skipButton != null);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
            return false;
        }
    }

    private boolean setupServerManager() {
        try {
            serverManager = ServerManager.getInstance(this);
            if (serverManager == null) return false;

            updateDeviceInfo();

            String defaultIp = serverManager.getServerIP();
            serverIpInput.setText(defaultIp);

            testButton.setOnClickListener(v -> testConnection());
            continueButton.setOnClickListener(v -> saveAndContinue());
            skipButton.setOnClickListener(v -> skipSetup());

            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error setting up ServerManager: " + e.getMessage(), e);
            return false;
        }
    }

    private void updateDeviceInfo() {
        try {
            String deviceType = ServerManager.isEmulator() ? "📱 Emulator" : "📱 Physical Device";
            String defaultIp = serverManager.getServerIP();
            String info = deviceType + "\nDefault IP: " + defaultIp + "\nPort: 5000";
            infoText.setText(info);
        } catch (Exception e) {
            Log.e(TAG, "Error updating device info: " + e.getMessage(), e);
        }
    }

    private void testConnection() {
        try {
            String ip = serverIpInput.getText().toString().trim();

            if (ip.isEmpty()) {
                statusText.setText("⚠️ Please enter an IP address");
                statusText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                return;
            }

            progressBar.setVisibility(View.VISIBLE);
            statusText.setText("Testing connection...");
            statusText.setTextColor(getResources().getColor(android.R.color.black));
            testButton.setEnabled(false);
            continueButton.setEnabled(false);

            String testUrl = "http://" + ip + ":5000/";
            RetrofitClient.initialize(testUrl);

            RetrofitClient.getApiService().getTweets().enqueue(new Callback<List<Tweet>>() {
                @Override
                public void onResponse(Call<List<Tweet>> call, Response<List<Tweet>> response) {
                    progressBar.setVisibility(View.GONE);
                    testButton.setEnabled(true);

                    if (response.isSuccessful()) {
                        statusText.setText("✅ Connection successful!");
                        statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                        continueButton.setEnabled(true);
                        connectionSuccessful = true;
                    } else {
                        statusText.setText("❌ Server error: " + response.code());
                        statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                        connectionSuccessful = false;
                    }
                }

                @Override
                public void onFailure(Call<List<Tweet>> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    testButton.setEnabled(true);
                    statusText.setText("❌ Connection failed: " + t.getMessage());
                    statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    connectionSuccessful = false;
                    RetrofitClient.initialize(serverManager.getServerUrl());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error testing connection: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveAndContinue() {
        try {
            if (!connectionSuccessful) {
                Toast.makeText(this, "Please test the connection first", Toast.LENGTH_SHORT).show();
                return;
            }

            String ip = serverIpInput.getText().toString().trim();
            serverManager.saveServerIP(ip);
            RetrofitClient.initialize(serverManager.getServerUrl());

            Toast.makeText(this, "Server configured successfully!", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        } catch (Exception e) {
            Log.e(TAG, "Error in saveAndContinue: " + e.getMessage(), e);
        }
    }

    private void skipSetup() {
        try {
            String defaultIp = serverManager.getServerIP();
            Toast.makeText(this, "Using default IP: " + defaultIp, Toast.LENGTH_SHORT).show();
            navigateToLogin();
        } catch (Exception e) {
            Log.e(TAG, "Error in skipSetup: " + e.getMessage(), e);
            navigateToLogin();
        }
    }

    private void navigateToLogin() {
        try {
            Intent intent = new Intent(ServerSetupActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to login: " + e.getMessage(), e);
            finish();
        }
    }

    private void showErrorAndNavigate(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        navigateToLogin();
    }
}
