
package src.dao.impl;

import java.util.ArrayList;
import java.util.List;

import src.dao.UserDAO;
import src.model.Buyer;
import src.model.Seller;
import src.model.User;
import src.model.UserRole;
import src.util.DBConnection;
import src.util.PasswordUtil;

import java.sql.*;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    private static final String SELECT_USER = "SELECT u.*, bp.address, sp.bio, sp.skills, " +
            "sp.experience, sp.is_verified " +
            "FROM users u " +
            "LEFT JOIN buyer_profiles bp ON u.user_id = bp.buyer_id " +
            "LEFT JOIN seller_profiles sp ON u.user_id = sp.seller_id ";

    // Save Buyer or Seller
    @Override
    public int saveUser(User user) {

        String userSql = "INSERT INTO users " +
                "(name, email, password_hash, role, phone, created_at, active) " +
                "VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP), ?)";

        String profileSql;

        if (user instanceof Buyer) {
            profileSql = "INSERT INTO buyer_profiles " +
                    "(buyer_id, address) VALUES (?, ?)";
        } else if (user instanceof Seller) {
            profileSql = "INSERT INTO seller_profiles " +
                    "(seller_id, bio, skills, experience, is_verified) " +
                    "VALUES (?, ?, ?, ?, ?)";
        } else {
            throw new IllegalArgumentException("Unsupported user subtype");
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement ps = con.prepareStatement(
                        userSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, user.getName());
                    ps.setString(2, user.getEmail());
                    ps.setString(3, user.getPassword());
                    ps.setString(4, dbRole(user.getRole()));
                    ps.setString(5, user.getPhone());
                    ps.setTimestamp(6, user.getCreatedAt());
                    ps.setBoolean(7, user.isActive());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("User ID was not generated.");
                        }
                        userId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(profileSql)) {

                    ps.setInt(1, userId);

                    if (user instanceof Buyer) {

                        Buyer buyer = (Buyer) user;
                        ps.setString(2, buyer.getAddress());

                    } else {

                        Seller seller = (Seller) user;

                        ps.setString(2, seller.getBio());
                        ps.setString(3, seller.getSkills());

                        String experience = seller.getExperience();

                        if (experience == null || experience.trim().isEmpty()) {
                            ps.setNull(4, Types.INTEGER);
                        } else {
                            ps.setInt(4, Integer.parseInt(experience.trim()));
                        }

                        ps.setBoolean(5, seller.isVerified());
                    }

                    ps.executeUpdate();
                }

                con.commit();
                return userId;

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not save user", e);
        }
    }

    // Get user by ID
    @Override
    public Optional<User> getUserById(int userId) {

        String sql = SELECT_USER + "WHERE u.user_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapUser(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not find user by ID", e);
        }
    }

    // Get user by email
    @Override
    public Optional<User> getUserByEmail(String email) {

        String sql = SELECT_USER + "WHERE u.email = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapUser(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not find user by email", e);
        }
    }

    // Get all users
    @Override
    public List<User> getAllUsers() {

        String sql = SELECT_USER + "ORDER BY u.user_id";

        List<User> users = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not retrieve all users", e);
        }

        return users;
    }

    // Validate login
    @Override
    public boolean validateLogin(String email, String password) {

        String sql = "SELECT password_hash FROM users " +
                "WHERE email = ? AND active = TRUE";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() &&
                        PasswordUtil.verifyPassword(
                                password,
                                rs.getString("password_hash"));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not validate login", e);
        }
    }

    // Update user profile
    @Override
    public boolean updateUser(User user) {

        String sql = "UPDATE users SET name=?, email=?, phone=? " +
                "WHERE user_id=?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPhone());
                ps.setInt(4, user.getUserId());

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }

                if (user instanceof Buyer) {

                    Buyer buyer = (Buyer) user;

                    try (PreparedStatement profile = con.prepareStatement(
                            "UPDATE buyer_profiles SET address=? WHERE buyer_id=?")) {

                        profile.setString(1, buyer.getAddress());
                        profile.setInt(2, user.getUserId());

                        profile.executeUpdate();
                    }

                } else if (user instanceof Seller) {

                    Seller seller = (Seller) user;

                    try (PreparedStatement profile = con.prepareStatement(
                            "UPDATE seller_profiles SET bio=?, skills=?, " +
                                    "experience=?, is_verified=? WHERE seller_id=?")) {

                        profile.setString(1, seller.getBio());
                        profile.setString(2, seller.getSkills());

                        String experience = seller.getExperience();

                        if (experience == null || experience.trim().isEmpty()) {
                            profile.setNull(3, Types.INTEGER);
                        } else {
                            profile.setInt(3, Integer.parseInt(experience.trim()));
                        }

                        profile.setBoolean(4, seller.isVerified());
                        profile.setInt(5, user.getUserId());

                        profile.executeUpdate();
                    }

                } else {
                    throw new IllegalArgumentException(
                            "Unsupported user subtype");
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not update user", e);
        }
    }

    // Soft delete user
    @Override
    public boolean deleteUser(int userId) {

        String sql = "UPDATE users SET active = FALSE WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Could not deactivate user", e);
        }
    }

    // Updates the active status of a user in the database
    @Override
    public boolean setUserActive(int userId, boolean active) {
        String sql = "UPDATE users SET active = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Could not update user status", e);
        }
    }

    // Convert ResultSet into Buyer or Seller object
    private User mapUser(ResultSet rs) throws SQLException {

        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String password = rs.getString("password_hash");
        String phone = rs.getString("phone");
        Timestamp createdAt = rs.getTimestamp("created_at");
        boolean active = rs.getBoolean("active");

        UserRole role = parseRole(rs.getString("role"));

        if (role == UserRole.BUYER) {

            return new Buyer(
                    id, name, email, password, phone,
                    createdAt, active, rs.getString("address"));
        }

        return new Seller(
                id, name, email, password, phone,
                createdAt, active,
                rs.getString("bio"),
                rs.getString("skills"),
                rs.getString("experience"),
                rs.getBoolean("is_verified"));
    }

    private String dbRole(UserRole role) {
        return role == UserRole.BUYER ? "BUYER" : "SELLER";
    }

    private UserRole parseRole(String value) {

        if ("BUYER".equalsIgnoreCase(value)) {
            return UserRole.BUYER;
        }

        if ("SELLER".equalsIgnoreCase(value)) {
            return UserRole.SELLER;
        }

        throw new IllegalArgumentException(
                "Unknown user role: " + value);
    }
}
