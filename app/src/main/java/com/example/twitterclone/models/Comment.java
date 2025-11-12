package com.example.twitterclone.models;
import com.example.twitterclone.models.Comment;

public class Comment {
    private int id;
    private String content;
    private String created_at;
    private User user;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
