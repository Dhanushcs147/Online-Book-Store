package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Book {
    private Long id;
    private String title;
    private String author;
    private String description;
    private BigDecimal price;
    private int stock;
    private String category;
    private String coverImage;
    private String isbn;
    private Double rating;
    private LocalDateTime createdAt;

    public Book() {}

    public Book(Long id, String title, String author, String description,
                BigDecimal price, int stock, String category,
                String coverImage, String isbn, Double rating, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.coverImage = coverImage;
        this.isbn = isbn;
        this.rating = rating;
        this.createdAt = createdAt;
    }

    // ── Getters ─────────────────────────────────────────────────
    public Long getId()               { return id; }
    public String getTitle()          { return title; }
    public String getAuthor()         { return author; }
    public String getDescription()    { return description; }
    public BigDecimal getPrice()      { return price; }
    public int getStock()             { return stock; }
    public String getCategory()       { return category; }
    public String getCoverImage()     { return coverImage; }
    public String getIsbn()           { return isbn; }
    public Double getRating()         { return rating; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(Long id)                    { this.id = id; }
    public void setTitle(String title)            { this.title = title; }
    public void setAuthor(String author)          { this.author = author; }
    public void setDescription(String description){ this.description = description; }
    public void setPrice(BigDecimal price)        { this.price = price; }
    public void setStock(int stock)               { this.stock = stock; }
    public void setCategory(String category)      { this.category = category; }
    public void setCoverImage(String coverImage)  { this.coverImage = coverImage; }
    public void setIsbn(String isbn)              { this.isbn = isbn; }
    public void setRating(Double rating)          { this.rating = rating; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }
}
