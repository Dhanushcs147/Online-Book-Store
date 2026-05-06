package com.bookstore.model;

import java.math.BigDecimal;

public class OrderItem {
    private Long id;
    private Long orderId;
    private Long bookId;
    private int  quantity;
    private BigDecimal unitPrice;

    // Denormalized
    private String bookTitle;
    private String bookCoverImage;

    public OrderItem() {}

    // ── Getters ─────────────────────────────────────────────────
    public Long getId()                { return id; }
    public Long getOrderId()           { return orderId; }
    public Long getBookId()            { return bookId; }
    public int  getQuantity()          { return quantity; }
    public BigDecimal getUnitPrice()   { return unitPrice; }
    public String getBookTitle()       { return bookTitle; }
    public String getBookCoverImage()  { return bookCoverImage; }

    public BigDecimal getSubtotal() {
        if (unitPrice == null) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(Long id)                       { this.id = id; }
    public void setOrderId(Long orderId)             { this.orderId = orderId; }
    public void setBookId(Long bookId)               { this.bookId = bookId; }
    public void setQuantity(int quantity)            { this.quantity = quantity; }
    public void setUnitPrice(BigDecimal unitPrice)   { this.unitPrice = unitPrice; }
    public void setBookTitle(String bookTitle)       { this.bookTitle = bookTitle; }
    public void setBookCoverImage(String img)        { this.bookCoverImage = img; }
}
