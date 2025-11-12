package com.example.twitterclone.models;

public class Message {
    private int id;
    private int sender_id;
    private int receiver_id;
    private String content;
    private String created_at;
    private boolean read;
    private User sender;
    private User receiver;
    private int currentUserId; // ADD THIS

    // ADD THIS METHOD
    public boolean isMine() {
        return sender_id == currentUserId;
    }

    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
    }

    // All other getters/setters stay the same...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSender_id() { return sender_id; }
    public void setSender_id(int sender_id) { this.sender_id = sender_id; }

    public int getReceiver_id() { return receiver_id; }
    public void setReceiver_id(int receiver_id) { this.receiver_id = receiver_id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }
}
