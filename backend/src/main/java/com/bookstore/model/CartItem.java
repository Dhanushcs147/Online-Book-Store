package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CartItem {
    private Long id;
    private Long cartId;
    private Long bookId;
    private int quantity;
    private LocalDateTime addedAt;

    // Denormalized book fields for convenience
    private String bookTitle;
    private String bookAuthor;
    private BigDecimal bookPrice;
    private String bookCoverImage;

    public CartItem() {}

    // ── Getters ─────────────────────────────────────────────────
    public Long getId()               { return id; }
    public Long getCartId()           { return cartId; }
    public Long getBookId()           { return bookId; }
    public int  getQuantity()         { return quantity; }
    public LocalDateTime getAddedAt() { return addedAt; }
    public String getBookTitle()      { return bookTitle; }
    public String getBookAuthor()     { return bookAuthor; }
    public BigDecimal getBookPrice()  { return bookPrice; }
    public String getBookCoverImage() { return bookCoverImage; }

    public BigDecimal getSubtotal() {
        if (bookPrice == null) return BigDecimal.ZERO;
        return bookPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(Long id)                     { this.id = id; }
    public void setCartId(Long cartId)             { this.cartId = cartId; }
    public void setBookId(Long bookId)             { this.bookId = bookId; }
    public void setQuantity(int quantity)          { this.quantity = quantity; }
    public void setAddedAt(LocalDateTime addedAt)  { this.addedAt = addedAt; }
    public void setBookTitle(String bookTitle)     { this.bookTitle = bookTitle; }
    public void setBookAuthor(String bookAuthor)   { this.bookAuthor = bookAuthor; }
    public void setBookPrice(BigDecimal bookPrice) { this.bookPrice = bookPrice; }
    public void setBookCoverImage(String img)      { this.bookCoverImage = img; }
}
