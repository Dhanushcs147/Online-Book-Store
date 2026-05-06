package com.bookstore.service;

import com.bookstore.model.Review;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;

    public ReviewService(ReviewRepository reviewRepository, BookRepository bookRepository) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
    }

    public List<Review> getReviewsByBook(Long bookId) {
        return reviewRepository.findByBookId(bookId);
    }

    public Review addReview(Long bookId, Long userId, int rating, String comment) {
        if (reviewRepository.existsByBookAndUser(bookId, userId)) {
            throw new IllegalArgumentException("You have already reviewed this book");
        }
        Review review = new Review();
        review.setBookId(bookId);
        review.setUserId(userId);
        review.setRating(rating);
        review.setComment(comment);
        reviewRepository.save(review);

        // Recalculate and update book rating
        Double avg = reviewRepository.getAverageRating(bookId);
        if (avg != null) {
            bookRepository.updateRating(bookId, Math.round(avg * 10.0) / 10.0);
        }

        return review;
    }
}
