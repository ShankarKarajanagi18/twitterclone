package com.example.twitterclone.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.twitterclone.R;
import com.example.twitterclone.adapters.NotificationAdapter;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Notification;
import com.example.twitterclone.utils.PrefsHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {
    private static final String TAG = "NotificationsActivity";

    private RecyclerView notificationsRecycler;
    private NotificationAdapter adapter;
    private List<Notification> notifications = new ArrayList<>();
    private PrefsHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        // ✅ FIXED: Changed from SharedPrefsHelper to PrefsHelper
        prefsHelper = new PrefsHelper(this);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        notificationsRecycler = findViewById(R.id.notificationsRecycler);

        // ✅ FIXED: Changed constructor order from (notifications, this, prefsHelper) to (this, notifications)
        adapter = new NotificationAdapter(this, notifications);
        notificationsRecycler.setLayoutManager(new LinearLayoutManager(this));
        notificationsRecycler.setAdapter(adapter);

        loadNotifications();
    }

    private void loadNotifications() {
        RetrofitClient.getApiService().getNotifications(prefsHelper.getAuthHeader())
                .enqueue(new Callback<List<Notification>>() {
                    @Override
                    public void onResponse(Call<List<Notification>> call, Response<List<Notification>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            notifications.clear();
                            notifications.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            Log.d(TAG, "Loaded " + notifications.size() + " notifications");
                        } else {
                            Log.e(TAG, "Failed to load notifications: " + response.code());
                            Toast.makeText(NotificationsActivity.this, "Failed to load notifications", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Notification>> call, Throwable t) {
                        Log.e(TAG, "Error loading notifications: " + t.getMessage());
                        Toast.makeText(NotificationsActivity.this, "Failed to load notifications", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
