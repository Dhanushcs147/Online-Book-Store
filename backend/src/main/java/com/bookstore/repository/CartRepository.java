package com.bookstore.repository;

import com.bookstore.model.CartItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class CartRepository {

    private final JdbcTemplate jdbc;

    public CartRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    // ── Row Mapper with JOIN ─────────────────────────────────────
    private final RowMapper<CartItem> cartItemRowMapper = (rs, row) -> {
        CartItem ci = new CartItem();
        ci.setId(rs.getLong("ci_id"));
        ci.setCartId(rs.getLong("cart_id"));
        ci.setBookId(rs.getLong("book_id"));
        ci.setQuantity(rs.getInt("quantity"));
        ci.setBookTitle(rs.getString("title"));
        ci.setBookAuthor(rs.getString("author"));
        ci.setBookPrice(rs.getBigDecimal("price"));
        ci.setBookCoverImage(rs.getString("cover_image"));
        return ci;
    };

    /** Get or create a cart for a user, returns cartId */
    public Long getOrCreateCart(Long userId) {
        List<Long> ids = jdbc.queryForList(
            "SELECT id FROM cart WHERE user_id = ?", Long.class, userId);
        if (!ids.isEmpty()) return ids.get(0);

        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO cart (user_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, userId);
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    public List<CartItem> findItemsByUserId(Long userId) {
        String sql = """
            SELECT ci.id AS ci_id, ci.cart_id, ci.book_id, ci.quantity,
                   b.title, b.author, b.price, b.cover_image
            FROM cart_items ci
            JOIN cart c ON ci.cart_id = c.id
            JOIN books b ON ci.book_id = b.id
            WHERE c.user_id = ?
            ORDER BY ci.added_at DESC
            """;
        return jdbc.query(sql, cartItemRowMapper, userId);
    }

    public Optional<CartItem> findItemByCartAndBook(Long cartId, Long bookId) {
        String sql = """
            SELECT ci.id AS ci_id, ci.cart_id, ci.book_id, ci.quantity,
                   b.title, b.author, b.price, b.cover_image
            FROM cart_items ci
            JOIN books b ON ci.book_id = b.id
            WHERE ci.cart_id = ? AND ci.book_id = ?
            """;
        List<CartItem> list = jdbc.query(sql, cartItemRowMapper, cartId, bookId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public void addItem(Long cartId, Long bookId, int quantity) {
        jdbc.update("""
            INSERT INTO cart_items (cart_id, book_id, quantity)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE quantity = quantity + ?
            """, cartId, bookId, quantity, quantity);
    }

    public void updateQuantity(Long cartItemId, int quantity) {
        jdbc.update("UPDATE cart_items SET quantity = ? WHERE id = ?", quantity, cartItemId);
    }

    public void removeItem(Long cartItemId) {
        jdbc.update("DELETE FROM cart_items WHERE id = ?", cartItemId);
    }

    public void clearCart(Long userId) {
        jdbc.update("""
            DELETE ci FROM cart_items ci
            JOIN cart c ON ci.cart_id = c.id
            WHERE c.user_id = ?
            """, userId);
    }

    public int getCartItemCount(Long userId) {
        Integer count = jdbc.queryForObject("""
            SELECT COALESCE(SUM(ci.quantity), 0)
            FROM cart_items ci
            JOIN cart c ON ci.cart_id = c.id
            WHERE c.user_id = ?
            """, Integer.class, userId);
        return count != null ? count : 0;
    }
}
