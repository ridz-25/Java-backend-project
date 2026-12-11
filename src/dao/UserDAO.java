package src.dao;

import java.util.Optional;

import src.model.User;

public interface UserDAO {

    int saveUser(User user);

    Optional<User> getUserById(int userId);

    Optional<User> getUserByEmail(String email);

    boolean validateLogin(String email, String password);

    boolean updateUser(User user);

    boolean deleteUser(int userId);
}