package src.dao;

import java.util.Optional;
import java.util.List;

import src.model.User;

public interface UserDAO {

    List<User> getAllUsers();

    int saveUser(User user);

    Optional<User> getUserById(int userId);

    Optional<User> getUserByEmail(String email);

    boolean validateLogin(String email, String password);

    boolean updateUser(User user);

    boolean deleteUser(int userId);

    boolean setUserActive(int userId, boolean active);
    
}