package src.dao;

import java.util.List;
import java.util.Optional;

import src.model.Review;

public interface ReviewDAO {

    int saveReview(Review review);

    Optional<Review> getReviewById(int reviewId);

    List<Review> getAllReviews();

    List<Review> getReviewsByGig(int gigId);

    List<Review> getReviewsBySeller(int sellerId);

    List<Review> getReviewsByBuyer(int buyerId);

    boolean updateReview(Review review);

    boolean deleteReview(int reviewId);

    double calculateAverageRating(int gigId);

    int countReviewsByGig(int gigId);
}
