package courseenroll.service;

import courseenroll.db.IUserDAO;
import courseenroll.model.User;
import courseenroll.util.HashUtil;

import java.util.regex.Pattern;

/*
    Service class for managing users
    Handles the validation of user data and the login and signup processes
*/
public class UserService
{
    private final IUserDAO userDAO;

    public UserService(IUserDAO userDAO)
    {
        this.userDAO = userDAO;
    }

    public String validateSignup(String fullName, String username, String email, String password)
    {
        if (fullName == null || fullName.isBlank()) return "Full name required";
        if (username == null || username.isBlank()) return "Username required";
        if (email == null || email.isBlank()) return "Email required";
        if (!isValidEmail(email)) return "Invalid email";
        String passwordMsg = validatePassword(password);
        if (passwordMsg != null) return passwordMsg;
        if (userDAO.isUsernameTaken(username)) return "Username already taken";
        if (userDAO.isEmailTaken(email)) return "Email already in use";

        return null;
    }

    public User signup(String fullName, String username, String email, String password)
    {
        String hash = HashUtil.sha256(password);
        if (hash == null) return null;
        User user = new User(fullName, username, email, hash);
        int id = userDAO.create(user);

        return id > 0 ? user : null;
    }

    // λ expression to check if the password is correct
    public User login(String username, String password)
    {
        return userDAO.findByUsername(username)
                .filter(u -> HashUtil.constantTimeEquals(u.getPasswordHash(), HashUtil.sha256(password)))
                .orElse(null);
    }

    public boolean updatePassword(int userId, String currentPassword, String newPassword)
    {
        User user = userDAO.findByUsername(Session.getCurrentUser().getUsername()).orElse(null);
        if (user == null || !HashUtil.constantTimeEquals(user.getPasswordHash(), HashUtil.sha256(currentPassword)))
        {
            return false;
        }

        String passwordMsg = validatePassword(newPassword);
        if (passwordMsg != null) return false;
        String newHash = HashUtil.sha256(newPassword);
        if (newHash == null) return false;

        return userDAO.updatePassword(userId, newHash);
    }

    // Basic regex email format check. Comprehensive real validation is my Day Job haha
    private boolean isValidEmail(String email)
    {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.compile(regex).matcher(email).matches();
    }

    // Generic password requirements scanner wall
    private String validatePassword(String password)
    {
        if (password == null || password.length() < 8) return "Password must be at least 8 characters";
        if (!password.matches(".*[A-Z].*")) return "Password must contain an uppercase letter";
        if (!password.matches(".*[a-z].*")) return "Password must contain a lowercase letter";
        if (!password.matches(".*[0-9].*")) return "Password must contain a number";
        if (!password.matches(".*[^A-Za-z0-9].*")) return "Password must contain a special character";

        return null;
    }
}