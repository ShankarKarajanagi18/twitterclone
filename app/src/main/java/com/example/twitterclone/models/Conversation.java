package com.example.twitterclone.models;

public class Conversation {
    private User other_user;
    private Message last_message;
    private int unread_count;

    public User getOther_user() { return other_user; }
    public void setOther_user(User other_user) { this.other_user = other_user; }

    public Message getLast_message() { return last_message; }
    public void setLast_message(Message last_message) { this.last_message = last_message; }

    public int getUnread_count() { return unread_count; }
    public void setUnread_count(int unread_count) { this.unread_count = unread_count; }
}
