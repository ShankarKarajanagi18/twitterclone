package com.example.twitterclone.models;

public class Notification {
    private int id;
    private String type; // "like", "retweet", "follow", "mention"
    private User user; // Who performed the action
    private Tweet tweet; // Related tweet (null for follow)
    private String created_at;
    private boolean read;

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Tweet getTweet() { return tweet; }
    public void setTweet(Tweet tweet) { this.tweet = tweet; }

    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
