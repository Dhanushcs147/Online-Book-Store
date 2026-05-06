package com.bookstore.repository;

import com.bookstore.model.Review;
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
public class ReviewRepository {

    private final JdbcTemplate jdbc;

    public ReviewRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private final RowMapper<Review> reviewRowMapper = (rs, row) -> {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setBookId(rs.getLong("book_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setUserName(rs.getString("user_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        return r;
    };

    public List<Review> findByBookId(Long bookId) {
        String sql = """
            SELECT r.*, u.name AS user_name
            FROM reviews r
            JOIN users u ON r.user_id = u.id
            WHERE r.book_id = ?
            ORDER BY r.created_at DESC
            """;
        return jdbc.query(sql, reviewRowMapper, bookId);
    }

    public boolean existsByBookAndUser(Long bookId, Long userId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM reviews WHERE book_id = ? AND user_id = ?",
            Integer.class, bookId, userId);
        return count != null && count > 0;
    }

    public Review save(Review review) {
        String sql = "INSERT INTO reviews (book_id, user_id, rating, comment) VALUES (?, ?, ?, ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, review.getBookId());
            ps.setLong(2, review.getUserId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            return ps;
        }, kh);
        review.setId(kh.getKey().longValue());
        return review;
    }

    public Double getAverageRating(Long bookId) {
        return jdbc.queryForObject(
            "SELECT AVG(rating) FROM reviews WHERE book_id = ?",
            Double.class, bookId);
    }
}
