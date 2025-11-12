package com.example.twitterclone.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.twitterclone.R;
import com.example.twitterclone.adapters.TweetAdapter;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Tweet;
import com.example.twitterclone.models.User;
import com.example.twitterclone.utils.ServerManager;
import com.example.twitterclone.utils.SharedPrefsHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout drawerLayout;
    private RecyclerView recyclerView;
    private TweetAdapter adapter;
    private List<Tweet> tweets;
    private FloatingActionButton fabCompose;
    private SwipeRefreshLayout swipeRefresh;
    private SharedPrefsHelper prefsHelper;
    private TabLayout tabLayout;
    private boolean showFollowingOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_main_with_drawer);

        prefsHelper = new SharedPrefsHelper(this);

        if (!prefsHelper.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Load user profile in drawer
        loadUserProfile();

        recyclerView = findViewById(R.id.recyclerView);
        fabCompose = findViewById(R.id.fabCompose);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tabLayout = findViewById(R.id.tabLayout);

        // Add tabs
        tabLayout.addTab(tabLayout.newTab().setText("For you"));
        tabLayout.addTab(tabLayout.newTab().setText("Following"));

        // Tab selection listener
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    // For you tab
                    showFollowingOnly = false;
                    loadTweets();
                } else {
                    // Following tab
                    showFollowingOnly = true;
                    loadFollowingTweets();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        tweets = new ArrayList<>();
        adapter = new TweetAdapter(this, tweets);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabCompose.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ComposeActivity.class));
        });

        swipeRefresh.setOnRefreshListener(() -> {
            if (showFollowingOnly) {
                loadFollowingTweets();
            } else {
                loadTweets();
            }
        });

        loadTweets();
    }

    private void loadUserProfile() {
        NavigationView navigationView = findViewById(R.id.nav_view);
        View headerView = navigationView.getHeaderView(0);

        TextView usernameText = headerView.findViewById(R.id.usernameText);
        TextView handleText = headerView.findViewById(R.id.handleText);

        // Load current user profile
        RetrofitClient.getApiService().getCurrentUser(prefsHelper.getAuthHeader())
                .enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            User user = response.body();
                            usernameText.setText(user.getUsername());
                            handleText.setText("@" + user.getUsername());
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        // Keep default values
                        usernameText.setText("User");
                        handleText.setText("@user");
                    }
                });
    }

    private void loadTweets() {
        RetrofitClient.getApiService().getTweets().enqueue(new Callback<List<Tweet>>() {
            @Override
            public void onResponse(Call<List<Tweet>> call, Response<List<Tweet>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    tweets.clear();
                    tweets.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load tweets", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tweet>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFollowingTweets() {
        swipeRefresh.setRefreshing(true);

        // Get tweets from followed users only
        RetrofitClient.getApiService().getFollowingTweets(prefsHelper.getAuthHeader())
                .enqueue(new Callback<List<Tweet>>() {
                    @Override
                    public void onResponse(Call<List<Tweet>> call, Response<List<Tweet>> response) {
                        swipeRefresh.setRefreshing(false);
                        if (response.isSuccessful() && response.body() != null) {
                            tweets.clear();
                            tweets.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            if (tweets.isEmpty()) {
                                Toast.makeText(MainActivity.this,
                                        "Follow users to see their tweets here",
                                        Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to load tweets", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Tweet>> call, Throwable t) {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile(); // Refresh user stats
        if (showFollowingOnly) {
            loadFollowingTweets();
        } else {
            loadTweets();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("user_id", prefsHelper.getUserId());
            startActivity(intent);
        } else if (id == R.id.nav_premium) {
            Toast.makeText(this, "Premium feature coming soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_bookmarks) {
            Toast.makeText(this, "Bookmarks coming soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_lists) {
            Toast.makeText(this, "Lists coming soon", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_messages) {
            startActivity(new Intent(this, MessagesActivity.class));

    } else if (id == R.id.nav_search) {
            startActivity(new Intent(this, SearchActivity.class));

        } else if (id == R.id.nav_notifications) {
            startActivity(new Intent(this, NotificationsActivity.class));
        }


        else if (id == R.id.nav_logout) {
            // Clear all shared preferences
            SharedPreferences prefs = getSharedPreferences("twitter_prefs", MODE_PRIVATE);
            prefs.edit().clear().commit();

            // Also clear via helper
            prefsHelper.clearAll();

            // Restart app from login
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }


        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
//idk