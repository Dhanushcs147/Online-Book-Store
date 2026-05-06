package com.bookstore.repository;

import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private final RowMapper<Order> orderRowMapper = (rs, row) -> {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setUserId(rs.getLong("user_id"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setStatus(rs.getString("status"));
        o.setShippingName(rs.getString("shipping_name"));
        o.setShippingEmail(rs.getString("shipping_email"));
        o.setShippingPhone(rs.getString("shipping_phone"));
        o.setShippingAddress(rs.getString("shipping_address"));
        o.setPaymentMethod(rs.getString("payment_method"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) o.setCreatedAt(ts.toLocalDateTime());
        return o;
    };

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, row) -> {
        OrderItem oi = new OrderItem();
        oi.setId(rs.getLong("id"));
        oi.setOrderId(rs.getLong("order_id"));
        oi.setBookId(rs.getLong("book_id"));
        oi.setQuantity(rs.getInt("quantity"));
        oi.setUnitPrice(rs.getBigDecimal("unit_price"));
        oi.setBookTitle(rs.getString("title"));
        oi.setBookCoverImage(rs.getString("cover_image"));
        return oi;
    };

    public Order save(Order order) {
        String sql = """
            INSERT INTO orders (user_id, total_amount, status,
                shipping_name, shipping_email, shipping_phone, shipping_address, payment_method)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getUserId());
            ps.setBigDecimal(2, order.getTotalAmount());
            ps.setString(3, order.getStatus() != null ? order.getStatus() : "CONFIRMED");
            ps.setString(4, order.getShippingName());
            ps.setString(5, order.getShippingEmail());
            ps.setString(6, order.getShippingPhone());
            ps.setString(7, order.getShippingAddress());
            ps.setString(8, order.getPaymentMethod() != null ? order.getPaymentMethod() : "CASH_ON_DELIVERY");
            return ps;
        }, kh);
        order.setId(kh.getKey().longValue());
        return order;
    }

    public void saveOrderItem(Long orderId, Long bookId, int qty, java.math.BigDecimal price) {
        jdbc.update(
            "INSERT INTO order_items (order_id, book_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
            orderId, bookId, qty, price);
    }

    public Optional<Order> findById(Long id) {
        List<Order> list = jdbc.query(
            "SELECT * FROM orders WHERE id = ?", orderRowMapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Order> findByUserId(Long userId) {
        return jdbc.query(
            "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC",
            orderRowMapper, userId);
    }

    public List<Order> findAll() {
        return jdbc.query(
            "SELECT * FROM orders ORDER BY created_at DESC",
            orderRowMapper);
    }

    public List<OrderItem> findItemsByOrderId(Long orderId) {
        String sql = """
            SELECT oi.*, b.title, b.cover_image
            FROM order_items oi
            JOIN books b ON oi.book_id = b.id
            WHERE oi.order_id = ?
            """;
        return jdbc.query(sql, orderItemRowMapper, orderId);
    }
}
