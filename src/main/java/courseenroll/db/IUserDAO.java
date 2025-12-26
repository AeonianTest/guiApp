package courseenroll.db;

import courseenroll.model.User;

import java.util.Optional;

/*
    Interface for the UserDAO class
    Handles the validation of user data, and the creation of users
*/
public interface IUserDAO
{
    // Validation operations
    boolean isUsernameTaken(String username);

    boolean isEmailTaken(String email);

    Optional<User> findByUsername(String username);
    
    Optional<User> findByUserId(int userId);

    // CRUD operations
    int create(User user);

    boolean updatePassword(int userId, String newPasswordHash);
}