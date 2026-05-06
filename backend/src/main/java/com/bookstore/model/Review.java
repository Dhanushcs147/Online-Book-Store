package com.bookstore.model;

import java.time.LocalDateTime;

public class Review {
    private Long id;
    private Long bookId;
    private Long userId;
    private int  rating;
    private String comment;
    private LocalDateTime createdAt;

    // Denormalized
    private String userName;

    public Review() {}

    // ── Getters ─────────────────────────────────────────────────
    public Long getId()                { return id; }
    public Long getBookId()            { return bookId; }
    public Long getUserId()            { return userId; }
    public int  getRating()            { return rating; }
    public String getComment()         { return comment; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public String getUserName()        { return userName; }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(Long id)                     { this.id = id; }
    public void setBookId(Long bookId)             { this.bookId = bookId; }
    public void setUserId(Long userId)             { this.userId = userId; }
    public void setRating(int rating)              { this.rating = rating; }
    public void setComment(String comment)         { this.comment = comment; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }
    public void setUserName(String userName)       { this.userName = userName; }
}
