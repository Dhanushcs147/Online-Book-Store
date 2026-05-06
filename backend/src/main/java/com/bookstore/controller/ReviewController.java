package com.bookstore.controller;

import com.bookstore.config.JwtUtil;
import com.bookstore.model.Review;
import com.bookstore.service.ReviewService;
import com.bookstore.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public ReviewController(ReviewService reviewService, JwtUtil jwtUtil, UserRepository userRepository) {
        this.reviewService = reviewService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    /** GET /api/reviews/book/{bookId} */
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<Review>> getReviews(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getReviewsByBook(bookId));
    }

    /** POST /api/reviews/book/{bookId} */
    @PostMapping("/book/{bookId}")
    public ResponseEntity<?> addReview(@PathVariable Long bookId,
                                        @RequestBody ReviewRequest body,
                                        HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        if (body.rating < 1 || body.rating > 5) {
            return ResponseEntity.badRequest().body(Map.of("error", "Rating must be between 1 and 5"));
        }

        try {
            Review review = reviewService.addReview(bookId, userId, body.rating, body.comment);
            return ResponseEntity.ok(review);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── Helpers ──────────────────────────────────────────────────
    private Long extractUserId(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) return null;
        String token = header.substring(7);
        if (!jwtUtil.isTokenValid(token)) return null;
        
        Long userId = jwtUtil.extractUserId(token);
        if (userId == null) return null;
        
        if (userRepository.findById(userId).isEmpty()) {
            return null;
        }
        
        return userId;
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
    }

    static class ReviewRequest {
        public int rating;
        public String comment;
    }
}
