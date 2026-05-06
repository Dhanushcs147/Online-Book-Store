package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private Long id;
    private Long userId;
    private BigDecimal totalAmount;
    private String status;
    private String shippingName;
    private String shippingEmail;
    private String shippingPhone;
    private String shippingAddress;
    private String paymentMethod;
    private LocalDateTime createdAt;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {}

    // ── Getters ─────────────────────────────────────────────────
    public Long getId()                { return id; }
    public Long getUserId()            { return userId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus()          { return status; }
    public String getShippingName()    { return shippingName; }
    public String getShippingEmail()   { return shippingEmail; }
    public String getShippingPhone()   { return shippingPhone; }
    public String getShippingAddress() { return shippingAddress; }
    public String getPaymentMethod()   { return paymentMethod; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public List<OrderItem> getItems()  { return items; }

    // ── Setters ─────────────────────────────────────────────────
    public void setId(Long id)                        { this.id = id; }
    public void setUserId(Long userId)                { this.userId = userId; }
    public void setTotalAmount(BigDecimal totalAmount){ this.totalAmount = totalAmount; }
    public void setStatus(String status)              { this.status = status; }
    public void setShippingName(String shippingName)  { this.shippingName = shippingName; }
    public void setShippingEmail(String shippingEmail){ this.shippingEmail = shippingEmail; }
    public void setShippingPhone(String shippingPhone){ this.shippingPhone = shippingPhone; }
    public void setShippingAddress(String addr)       { this.shippingAddress = addr; }
    public void setPaymentMethod(String pm)           { this.paymentMethod = pm; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setItems(List<OrderItem> items)       { this.items = items; }
}
