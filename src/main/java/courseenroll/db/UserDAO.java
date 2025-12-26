package courseenroll.db;

import courseenroll.model.User;

import java.sql.*;
import java.util.Optional;

/*
    DAO class for managing users
    Handles the retrieval of users by username and user ID, and the creation of users
    Provides methods for checking if a username or email is taken, and for creating users
*/
public class UserDAO implements IUserDAO
{
    private static final String CHECK_USERNAME_EXISTS = "SELECT 1 FROM users WHERE username = ?";
    private static final String CHECK_EMAIL_EXISTS = "SELECT 1 FROM users WHERE email = ?";
    private static final String INSERT_USER = "INSERT INTO users (full_name, username, email, password_hash, is_admin) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_USERNAME = "SELECT user_id, full_name, username, email, password_hash, is_admin, created_at FROM users WHERE username = ?";
    private static final String SELECT_BY_USER_ID = "SELECT user_id, full_name, username, email, password_hash, is_admin, created_at FROM users WHERE user_id = ?";
    private static final String UPDATE_PASSWORD = "UPDATE users SET password_hash = ? WHERE user_id = ?";

    private Connection getConnection()
    {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean isUsernameTaken(String username)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(CHECK_USERNAME_EXISTS))
        {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return true;
        }
    }

    @Override
    public boolean isEmailTaken(String email)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(CHECK_EMAIL_EXISTS))
        {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return true;
        }
    }

    @Override
    public int create(User user)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS))
        {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());
            ps.setBoolean(5, user.isAdmin());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys())
            {
                if (keys.next())
                {
                    int id = keys.getInt(1);
                    user.setUserId(id);
                    return id;
                }
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return -1;
    }

    @Override
    public Optional<User> findByUsername(String username)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_USERNAME))
        {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findByUserId(int userId)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_USER_ID))
        {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public boolean updatePassword(int userId, String newPasswordHash)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(UPDATE_PASSWORD))
        {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    // DB -> User object
    private User mapRow(ResultSet rs) throws SQLException
    {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setAdmin(rs.getBoolean("is_admin"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        
        return u;
    }
}