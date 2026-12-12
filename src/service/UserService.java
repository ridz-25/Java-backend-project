
package src.service;

import java.sql.Timestamp;
import java.util.List;

import src.dao.UserDAO;
import src.dao.impl.UserDAOImpl;
import src.model.User;
import src.model.Buyer;
import src.model.Seller;
import src.util.ValidationUtil;
import src.util.PasswordUtil;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    // Register Buyer
    public Buyer registerBuyer(
            String name,
            String email,
            String password,
            String phone,
            String address) {

        if (ValidationUtil.isEmpty(name) ||
                ValidationUtil.isEmpty(address)) {
            throw new IllegalArgumentException(
                    "Name and address cannot be empty.");
        }

        validateCommonDetails(email, password, phone);
        checkDuplicateEmail(email);

        String hashedPassword = PasswordUtil.hashPassword(password);

        Buyer buyer = new Buyer(
                0,
                name.trim(),
                email.trim(),
                hashedPassword,
                phone.trim(),
                new Timestamp(System.currentTimeMillis()),
                true,
                address.trim());

        int userId = userDAO.saveUser(buyer);

        return userDAO.getUserById(userId)
                .filter(Buyer.class::isInstance)
                .map(Buyer.class::cast)
                .orElseThrow(() -> new RuntimeException("Buyer registration could not be verified."));
    }

    // Register Seller
    public Seller registerSeller(
            String name,
            String email,
            String password,
            String phone,
            String bio,
            String skills,
            String experience) {

        if (ValidationUtil.isEmpty(name)) {
            throw new IllegalArgumentException(
                    "Name cannot be empty.");
        }

        validateCommonDetails(email, password, phone);
        checkDuplicateEmail(email);

        if (experience != null && !experience.trim().isEmpty()) {
            try {
                if (Integer.parseInt(experience.trim()) < 0) {
                    throw new IllegalArgumentException(
                            "Experience cannot be negative.");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Experience must be a valid number.");
            }
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        Seller seller = new Seller(
                0,
                name.trim(),
                email.trim(),
                hashedPassword,
                phone.trim(),
                new Timestamp(System.currentTimeMillis()),
                true,
                bio == null ? "" : bio.trim(),
                skills == null ? "" : skills.trim(),
                experience == null ? "" : experience.trim(),
                false);

        int userId = userDAO.saveUser(seller);

        return userDAO.getUserById(userId)
                .filter(Seller.class::isInstance)
                .map(Seller.class::cast)
                .orElseThrow(() -> new RuntimeException("Seller registration could not be verified."));
    }

    // Common validation
    private void validateCommonDetails(
            String email,
            String password,
            String phone) {

        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters, " +
                            "uppercase, lowercase, digit and special character.");
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone number.");
        }
    }

    // Check duplicate email in database
    private void checkDuplicateEmail(String email) {

        if (userDAO.getUserByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException(
                    "Email is already registered.");
        }
    }

    // Login
    public User login(String email, String password) {

        if (ValidationUtil.isEmpty(email) ||
                ValidationUtil.isEmpty(password)) {
            return null;
        }

        User user = userDAO.getUserByEmail(email.trim())
                .orElse(null);

        if (user == null || !user.isActive()) {
            return null;
        }

        return PasswordUtil.verifyPassword(
                password, user.getPassword()) ? user : null;
    }

    // Find user by ID
    public User getUserById(int userId) {
        return userDAO.getUserById(userId).orElse(null);
    }

    // Updates user account status through UserDAO
    public boolean setUserActive(int userId, boolean active) {
        return userDAO.setUserActive(userId, active);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    // Update profile
    public boolean updateProfile(
            int userId,
            String name,
            String phone) {

        User user = getUserById(userId);

        if (user == null ||
                ValidationUtil.isEmpty(name) ||
                !ValidationUtil.isValidPhone(phone)) {
            return false;
        }

        user.setName(name.trim());
        user.setPhone(phone.trim());

        return userDAO.updateUser(user);
    }
}
