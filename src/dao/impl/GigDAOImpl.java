
package src.dao.impl;

import src.dao.GigDAO;
import src.model.Gig;
import src.model.GigStatus;
import src.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GigDAOImpl implements GigDAO {

    // Save a new gig
    @Override
    public int saveGig(Gig gig) {

        String sql = "INSERT INTO gigs " +
                "(title, description, seller_id, category_id, " +
                "price, delivery_time, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, gig.getTitle());
            ps.setString(2, gig.getDescription());
            ps.setInt(3, gig.getSellerId());
            ps.setInt(4, gig.getCategoryId());
            ps.setDouble(5, gig.getPrice());
            ps.setInt(6, parseDeliveryTime(gig.getDeliveryTime()));
            ps.setString(7, gig.getStatus().name());

            int rows = ps.executeUpdate();

            if (rows == 1) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }

            throw new SQLException("Gig ID was not generated.");

        } catch (SQLException e) {
            throw new RuntimeException("Could not save gig", e);
        }
    }
    // Get gig by ID
    @Override
    public Optional<Gig> getGigById(int gigId) {

        String sql = "SELECT * FROM gigs WHERE gig_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gigId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapGig(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not find gig", e);
        }
    }

    // Get all non-deleted gigs
    @Override
    public List<Gig> getAllGigs() {

        String sql = "SELECT * FROM gigs " +
                "WHERE status <> 'DELETED' ORDER BY created_at DESC";

        return queryGigs(sql, null);
    }

    // Get gigs by seller
    @Override
    public List<Gig> getGigsBySeller(int sellerId) {

        String sql = "SELECT * FROM gigs " +
                "WHERE seller_id = ? ORDER BY created_at DESC";

        return queryGigs(sql, sellerId);
    }

    // Get active gigs by category
    @Override
    public List<Gig> getGigsByCategory(int categoryId) {

        String sql = "SELECT * FROM gigs " +
                "WHERE category_id = ? AND status = 'ACTIVE'";

        return queryGigs(sql, categoryId);
    }

    // Search active gigs
    @Override
    public List<Gig> searchGigs(String keyword) {

        String sql = "SELECT * FROM gigs " +
                "WHERE status = 'ACTIVE' " +
                "AND (title LIKE ? OR description LIKE ?) " +
                "ORDER BY created_at DESC";

        List<Gig> gigs = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";

            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    gigs.add(mapGig(rs));
                }
            }

            return gigs;

        } catch (SQLException e) {
            throw new RuntimeException("Could not search gigs", e);
        }
    }

    // Update gig
    @Override
    public boolean updateGig(Gig gig) {

        String sql = "UPDATE gigs SET title=?, description=?, " +
                "category_id=?, price=?, delivery_time=?, " +
                "status=?, updated_at=CURRENT_TIMESTAMP WHERE gig_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, gig.getTitle());
            ps.setString(2, gig.getDescription());
            ps.setInt(3, gig.getCategoryId());
            ps.setDouble(4, gig.getPrice());
            ps.setInt(5, parseDeliveryTime(gig.getDeliveryTime()));
            ps.setString(6, gig.getStatus().name());
            ps.setInt(7, gig.getGigId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Could not update gig", e);
        }
    }

    // Soft delete gig
    @Override
    public boolean deleteGig(int gigId) {

        String sql = "UPDATE gigs SET status='DELETED', " +
                "updated_at=CURRENT_TIMESTAMP WHERE gig_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gigId);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Could not delete gig", e);
        }
    }

    // Execute queries and collect gigs
    private List<Gig> queryGigs(String sql, Integer parameter) {

        List<Gig> gigs = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (parameter != null) {
                ps.setInt(1, parameter);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    gigs.add(mapGig(rs));
                }
            }

            return gigs;

        } catch (SQLException e) {
            throw new RuntimeException("Could not retrieve gigs", e);
        }
    }

    // Convert database record into Gig object
    private Gig mapGig(ResultSet rs) throws SQLException {

        return new Gig(
                rs.getInt("gig_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getInt("seller_id"),
                rs.getInt("category_id"),
                rs.getDouble("price"),
                String.valueOf(rs.getInt("delivery_time")),
                GigStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at"),
                rs.getDouble("avg_rating"),
                rs.getInt("review_count")
        );
    }

    // Convert delivery time from String to database INT
    private int parseDeliveryTime(String deliveryTime) {

        try {
            int days = Integer.parseInt(deliveryTime.trim());

            if (days <= 0) {
                throw new IllegalArgumentException(
                        "Delivery time must be greater than zero.");
            }

            return days;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Delivery time must be a numeric value in days.", e);
        }
    }
}
