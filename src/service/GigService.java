
package src.service;
import java.util.stream.Collectors;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.dao.GigDAO;
import src.dao.impl.GigDAOImpl;
import src.model.Gig;
import src.model.GigStatus;
import src.model.User;
import src.model.Seller;
import src.model.Category;
import src.util.ValidationUtil;

public class GigService {

    private final GigDAO gigDAO;
    private final UserService userService;
    private final CategoryService categoryService;

    public GigService(
            UserService userService,
            CategoryService categoryService) {

        this.gigDAO = new GigDAOImpl();
        this.userService = userService;
        this.categoryService = categoryService;
    }

    // Check whether user is a valid seller
    private boolean isValidSeller(int sellerId) {

        User user = userService.getUserById(sellerId);

        return user instanceof Seller && user.isActive();
    }

    // Check whether category exists
    private boolean isValidCategory(int categoryId) {

        Category category =
                categoryService.getCategoryById(categoryId);

        return category != null;
    }

    // Validate delivery time
    private boolean isValidDeliveryTime(String deliveryTime) {

        if (ValidationUtil.isEmpty(deliveryTime)) {
            return false;
        }

        try {
            return Integer.parseInt(deliveryTime.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Create new Gig
    public Gig createGig(
            int sellerId,
            String title,
            String description,
            int categoryId,
            double price,
            String deliveryTime) {

        if (!isValidSeller(sellerId)) {
            throw new IllegalArgumentException("Invalid seller.");
        }

        if (ValidationUtil.isEmpty(title) ||
            ValidationUtil.isEmpty(description) ||
            !isValidDeliveryTime(deliveryTime)) {

            throw new IllegalArgumentException(
                    "Invalid gig details or delivery time.");
        }

        if (price <= 0 || Double.isNaN(price) ||
            Double.isInfinite(price)) {

            throw new IllegalArgumentException(
                    "Price must be greater than zero.");
        }

        if (!isValidCategory(categoryId)) {
            throw new IllegalArgumentException(
                    "Category does not exist.");
        }

        Timestamp currentTime =
                new Timestamp(System.currentTimeMillis());

        Gig gig = new Gig(
                0,
                title.trim(),
                description.trim(),
                sellerId,
                categoryId,
                price,
                deliveryTime.trim(),
                GigStatus.ACTIVE,
                currentTime,
                currentTime,
                0.0,
                0
        );

        int generatedId = gigDAO.saveGig(gig);

        return gigDAO.getGigById(generatedId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Gig was saved but could not be retrieved."));
    }

    // Find Gig by ID
    public Gig getGigById(int gigId) {

        Optional<Gig> result = gigDAO.getGigById(gigId);

        if (result.isPresent() &&
            result.get().getStatus() != GigStatus.DELETED) {

            return result.get();
        }

        return null;
    }

    // Get all active Gigs
    // public List<Gig> getAllGigs() {

    //     List<Gig> allGigs = gigDAO.getAllGigs();
    //     List<Gig> activeGigs = new ArrayList<>();

    //     for (Gig gig : allGigs) {
    //         if (gig.getStatus() == GigStatus.ACTIVE) {
    //             activeGigs.add(gig);
    //         }
    //     }

    //     return activeGigs;
    // }
    public List<Gig> getAllGigs() {

    return gigDAO.getAllGigs()
            .stream()
            .filter(gig -> gig.getStatus() == GigStatus.ACTIVE)
            .sorted((g1, g2) ->
                    Double.compare(g1.getPrice(), g2.getPrice()))
            .collect(Collectors.toList());
}



    // Get Gigs by Seller
    // public List<Gig> getGigsBySeller(int sellerId) {

    //     List<Gig> sellerGigs =
    //             gigDAO.getGigsBySeller(sellerId);

    //     List<Gig> result = new ArrayList<>();

    //     for (Gig gig : sellerGigs) {
    //         if (gig.getStatus() != GigStatus.DELETED) {
    //             result.add(gig);
    //         }
    //     }

    //     return result;
    // }

    public List<Gig> getGigsBySeller(int sellerId) {

    return gigDAO.getGigsBySeller(sellerId)
            .stream()
            .filter(gig -> gig.getStatus() != GigStatus.DELETED)
            .collect(Collectors.toList());
}

    // Get Gigs by Category
    public List<Gig> getGigsByCategory(int categoryId) {

        return gigDAO.getGigsByCategory(categoryId);
    }

    // Search Gigs
    public List<Gig> searchGigs(String keyword) {

        if (ValidationUtil.isEmpty(keyword)) {
            return new ArrayList<>();
        }

        return gigDAO.searchGigs(keyword.trim());
    }

    // Update Gig
    public boolean updateGig(
            int gigId,
            int sellerId,
            String title,
            String description,
            int categoryId,
            double price,
            String deliveryTime) {

        Gig gig = getGigById(gigId);

        if (gig == null ||
            gig.getSellerId() != sellerId ||
            !isValidSeller(sellerId)) {

            return false;
        }

        if (ValidationUtil.isEmpty(title) ||
            ValidationUtil.isEmpty(description) ||
            !isValidDeliveryTime(deliveryTime) ||
            price <= 0 || Double.isNaN(price) ||
            Double.isInfinite(price) ||
            !isValidCategory(categoryId)) {

            return false;
        }

        gig.setTitle(title.trim());
        gig.setDescription(description.trim());
        gig.setCategoryId(categoryId);
        gig.setPrice(price);
        gig.setDeliveryTime(deliveryTime.trim());
        gig.updateGig();

        return gigDAO.updateGig(gig);
    }

    // Delete Gig (Soft Delete)
    public boolean deleteGig(int gigId, int sellerId) {

        Gig gig = getGigById(gigId);

        if (gig == null ||
            gig.getSellerId() != sellerId) {

            return false;
        }

        return gigDAO.deleteGig(gigId);
    }

    // Activate Gig
    public boolean activateGig(int gigId, int sellerId) {

        Gig gig = getGigById(gigId);

        if (gig == null ||
            gig.getSellerId() != sellerId ||
            !isValidSeller(sellerId)) {

            return false;
        }

        gig.activate();

        return gigDAO.updateGig(gig);
    }

    // Deactivate Gig
    public boolean deactivateGig(int gigId, int sellerId) {

        Gig gig = getGigById(gigId);

        if (gig == null ||
            gig.getSellerId() != sellerId) {

            return false;
        }

        gig.deactivate();

        return gigDAO.updateGig(gig);
    }
}
