package com.example.twitterclone.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.twitterclone.R;
import com.example.twitterclone.adapters.UserAdapter;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {
    private static final String TAG = "SearchActivity";

    private EditText searchInput;
    private RecyclerView searchResults;
    private UserAdapter adapter;
    private List<User> users = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchInput = findViewById(R.id.searchInput);
        searchResults = findViewById(R.id.searchResults);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        // ✅ FIXED: Changed constructor order from (users, this) to (this, users)
        adapter = new UserAdapter(this, users);
        searchResults.setLayoutManager(new LinearLayoutManager(this));
        searchResults.setAdapter(adapter);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    searchUsers(s.toString());
                } else {
                    users.clear();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void searchUsers(String query) {
        RetrofitClient.getApiService().searchUsers(query)
                .enqueue(new Callback<List<User>>() {
                    @Override
                    public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            users.clear();
                            users.addAll(response.body());
                            adapter.notifyDataSetChanged();
                            Log.d(TAG, "Found " + users.size() + " users");
                        } else {
                            Log.e(TAG, "Search failed with code: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<User>> call, Throwable t) {
                        Toast.makeText(SearchActivity.this, "Search failed", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Search error: " + t.getMessage());
                    }
                });
    }
}
