package com.bookstore.repository;

import com.bookstore.model.Book;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    private final JdbcTemplate jdbc;

    public BookRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ── Row Mapper ───────────────────────────────────────────────
    private final RowMapper<Book> bookRowMapper = (rs, row) -> {
        Book b = new Book();
        b.setId(rs.getLong("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setDescription(rs.getString("description"));
        b.setPrice(rs.getBigDecimal("price"));
        b.setStock(rs.getInt("stock"));
        b.setCategory(rs.getString("category"));
        b.setCoverImage(rs.getString("cover_image"));
        b.setIsbn(rs.getString("isbn"));
        b.setRating(rs.getDouble("rating"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) b.setCreatedAt(ts.toLocalDateTime());
        return b;
    };

    // ── Queries ──────────────────────────────────────────────────
    public List<Book> findAll() {
        return jdbc.query(
            "SELECT * FROM books ORDER BY created_at DESC",
            bookRowMapper);
    }

    public List<Book> searchByTitle(String keyword) {
        String like = "%" + keyword + "%";
        return jdbc.query(
            "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? ORDER BY title",
            bookRowMapper, like, like);
    }

    public List<Book> findByCategory(String category) {
        return jdbc.query(
            "SELECT * FROM books WHERE category = ? ORDER BY title",
            bookRowMapper, category);
    }

    public Optional<Book> findById(Long id) {
        List<Book> list = jdbc.query(
            "SELECT * FROM books WHERE id = ?",
            bookRowMapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<String> findAllCategories() {
        return jdbc.queryForList(
            "SELECT DISTINCT category FROM books WHERE category IS NOT NULL ORDER BY category",
            String.class);
    }

    public Book save(Book book) {
        String sql = """
            INSERT INTO books (title, author, description, price, stock, category, cover_image, isbn, rating)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getDescription());
            ps.setBigDecimal(4, book.getPrice());
            ps.setInt(5, book.getStock());
            ps.setString(6, book.getCategory());
            ps.setString(7, book.getCoverImage());
            ps.setString(8, book.getIsbn());
            ps.setObject(9, book.getRating());
            return ps;
        }, keyHolder);
        book.setId(keyHolder.getKey().longValue());
        return book;
    }

    public void updateRating(Long bookId, double avgRating) {
        jdbc.update("UPDATE books SET rating = ? WHERE id = ?", avgRating, bookId);
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM books WHERE id = ?", id);
    }
}

