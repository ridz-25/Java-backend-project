
package src.dao.impl;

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

    @Override
    public boolean saveUser(User user) {

        String sql = "INSERT INTO users " +
                "(name, email, password_hash, role, phone, created_at, active) " +
                "VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP), ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPassword());
                ps.setString(4, dbRole(user.getRole()));
                ps.setString(5, user.getPhone());
                ps.setTimestamp(6, user.getCreatedAt());
                ps.setBoolean(7, user.isActive());

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }

                int userId;

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        con.rollback();
                        return false;
                    }
                    userId = keys.getInt(1);
                }

                if (user instanceof Buyer) {
                    Buyer buyer = (Buyer) user;

                    try (PreparedStatement profile = con.prepareStatement(
                            "INSERT INTO buyer_profiles (buyer_id, address) VALUES (?, ?)")) {

                        profile.setInt(1, userId);
                        profile.setString(2, buyer.getAddress());
                        profile.executeUpdate();
                    }

                } else if (user instanceof Seller) {
                    Seller seller = (Seller) user;

                    try (PreparedStatement profile = con.prepareStatement(
                            "INSERT INTO seller_profiles " +
                                    "(seller_id, bio, skills, experience, is_verified) " +
                                    "VALUES (?, ?, ?, ?, ?)")) {

                        profile.setInt(1, userId);
                        profile.setString(2, seller.getBio());
                        profile.setString(3, seller.getSkills());
                        profile.setInt(4, Integer.parseInt(seller.getExperience()));
                        profile.setBoolean(5, seller.isVerified());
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
            throw new RuntimeException("Could not save user", e);
        }
    }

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
                        profile.setInt(3, Integer.parseInt(seller.getExperience()));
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
