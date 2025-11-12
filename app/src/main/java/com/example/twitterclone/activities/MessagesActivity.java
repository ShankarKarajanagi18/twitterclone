package com.example.twitterclone.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.twitterclone.R;
import com.example.twitterclone.adapters.ConversationAdapter;
import com.example.twitterclone.api.RetrofitClient;
import com.example.twitterclone.models.Conversation;
import com.example.twitterclone.utils.SharedPrefsHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MessagesActivity extends AppCompatActivity {
    private RecyclerView conversationsRecycler;
    private ConversationAdapter adapter;
    private List<Conversation> conversations = new ArrayList<>();
    private SharedPrefsHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        prefsHelper = new SharedPrefsHelper(this);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        conversationsRecycler = findViewById(R.id.conversationsRecycler);
        adapter = new ConversationAdapter(this, conversations);

        conversationsRecycler.setLayoutManager(new LinearLayoutManager(this));
        conversationsRecycler.setAdapter(adapter);

        loadConversations();
    }

    private void loadConversations() {
        RetrofitClient.getApiService().getConversations(prefsHelper.getAuthHeader())
                .enqueue(new Callback<List<Conversation>>() {
                    @Override
                    public void onResponse(Call<List<Conversation>> call, Response<List<Conversation>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            conversations.clear();
                            conversations.addAll(response.body());
                            adapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Conversation>> call, Throwable t) {
                        Toast.makeText(MessagesActivity.this, "Failed to load messages", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadConversations();
    }
}
