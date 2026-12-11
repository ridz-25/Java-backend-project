
package src.service;

import java.sql.Timestamp;
import java.util.List;

import src.dao.ReviewDAO;
import src.dao.impl.ReviewDAOImpl;
import src.model.Review;
import src.model.Rating;
import src.model.Order;
import src.model.OrderStatus;
import src.model.Buyer;
import src.model.User;
// import src.model.Gig;
import src.util.ValidationUtil;
import src.dto.RatingSummaryDTO;

public class ReviewService {

    private final ReviewDAO reviewDAO;
    private final UserService userService;
    private final OrderService orderService;
    // private final GigService gigService;

    public ReviewService(
            UserService userService,
            OrderService orderService,
            GigService gigService) {

        this.reviewDAO = new ReviewDAOImpl();
        this.userService = userService;
        this.orderService = orderService;
        // this.gigService = gigService;
    }

    // Add Review
    public Review addReview(
            int orderId,
            int buyerId,
            int rating,
            String comment) {

        User user = userService.getUserById(buyerId);

        if (!(user instanceof Buyer) || !user.isActive()) {
            throw new IllegalArgumentException(
                    "Only active buyers can add reviews.");
        }

        Order order = orderService.getOrderById(orderId);

        if (order == null ||
                order.getBuyerId() != buyerId ||
                order.getStatus() != OrderStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "Review can only be added to your completed order.");
        }

        if (!ValidationUtil.isValidRating(rating)) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }

        for (Review existingReview : reviewDAO.getReviewsByGig(order.getGigId())) {

            if (existingReview.getOrderId() == orderId) {
                throw new IllegalArgumentException(
                        "This order already has a review.");
            }
        }

        Review review = new Review(
                0,
                orderId,
                order.getGigId(),
                buyerId,
                rating,
                comment == null ? "" : comment.trim(),
                new Timestamp(System.currentTimeMillis()));

        int generatedId = reviewDAO.saveReview(review);

        if (generatedId <= 0) {
            throw new RuntimeException("Review could not be saved.");
        }

        return reviewDAO.getReviewById(generatedId)
                .orElseThrow(() -> new RuntimeException(
                        "Saved review could not be retrieved."));
    }

    // Get Review by ID
    public Review getReviewById(int reviewId) {
        return reviewDAO.getReviewById(reviewId).orElse(null);
    }

    // Get all Reviews
    public List<Review> getAllReviews() {
        return reviewDAO.getAllReviews();
    }

    // Get Reviews by Gig
    public List<Review> getReviewsByGig(int gigId) {
        return reviewDAO.getReviewsByGig(gigId);
    }

    // Get Reviews by Buyer
    public List<Review> getReviewsByBuyer(int buyerId) {
        return reviewDAO.getReviewsByBuyer(buyerId);
    }

    // Get Reviews by Seller
    public List<Review> getReviewsBySeller(int sellerId) {
        return reviewDAO.getReviewsBySeller(sellerId);
    }

    // Update Review
    public boolean updateReview(
            int reviewId,
            int buyerId,
            int newRating,
            String newComment) {

        Review review = getReviewById(reviewId);

        if (review == null ||
                review.getReviewerId() != buyerId ||
                !ValidationUtil.isValidRating(newRating)) {
            return false;
        }

        review.setRating(newRating);
        review.setComment(
                newComment == null ? "" : newComment.trim());

        return reviewDAO.updateReview(review);
    }

    // Delete Review
    public boolean deleteReview(int reviewId, int buyerId) {

        Review review = getReviewById(reviewId);

        if (review == null ||
                review.getReviewerId() != buyerId) {
            return false;
        }

        return reviewDAO.deleteReview(reviewId);
    }

    // Get Rating Summary
    public Rating getRatingByGig(int gigId) {

        double averageRating = reviewDAO.calculateAverageRating(gigId);

        int totalReviews = reviewDAO.countReviewsByGig(gigId);

        return new Rating(
                0,
                gigId,
                averageRating,
                totalReviews);
    }

    // Get Rating Summary using DTO
    public RatingSummaryDTO getRatingSummaryByGig(int gigId) {

        List<Review> reviews = reviewDAO.getReviewsByGig(gigId);

        int totalReviews = reviews.size();
        int fiveStarCount = 0;
        int fourStarCount = 0;
        int threeStarCount = 0;
        int twoStarCount = 0;
        int oneStarCount = 0;

        for (Review review : reviews) {

            switch (review.getRating()) {
                case 5:
                    fiveStarCount++;
                    break;
                case 4:
                    fourStarCount++;
                    break;
                case 3:
                    threeStarCount++;
                    break;
                case 2:
                    twoStarCount++;
                    break;
                case 1:
                    oneStarCount++;
                    break;
            }
        }

        double averageRating = totalReviews == 0
                ? 0.0
                : reviewDAO.calculateAverageRating(gigId);

        return new RatingSummaryDTO(
                averageRating,
                totalReviews,
                fiveStarCount,
                fourStarCount,
                threeStarCount,
                twoStarCount,
                oneStarCount);
    }
}
