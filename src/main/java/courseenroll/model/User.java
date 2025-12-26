package courseenroll.model;

import java.sql.Timestamp;

/*
    Represents a student/user of the application
    No seeding, manually created in the application
    Supports admin role for admin functions
*/
public class User
{
    private int userId;
    private String fullName;
    private String username;
    private String email;
    private String passwordHash;
    private boolean isAdmin;
    private Timestamp createdAt;

    // Constructors
    public User() {}

    public User(String fullName, String username, String email, String passwordHash)
    {
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isAdmin = false; // Default to regular user
    }

    public User(String fullName, String username, String email, String passwordHash, boolean isAdmin)
    {
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isAdmin = isAdmin;
    }

    public User(int userId, String fullName, String username, String email, String passwordHash, Timestamp createdAt)
    {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isAdmin = false; // Default to regular user
        this.createdAt = createdAt;
    }

    public User(int userId, String fullName, String username, String email, String passwordHash, boolean isAdmin, Timestamp createdAt)
    {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isAdmin = isAdmin;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getUserId() {return userId;}

    public void setUserId(int userId) {this.userId = userId;}

    public String getFullName() {return fullName;}

    public void setFullName(String fullName) {this.fullName = fullName;}

    public String getUsername() {return username;}

    public void setUsername(String username) {this.username = username;}

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}

    public String getPasswordHash() {return passwordHash;}

    public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;}

    public boolean isAdmin() {return isAdmin;}

    public void setAdmin(boolean admin) {this.isAdmin = admin;}

    public Timestamp getCreatedAt() {return createdAt;}

    public void setCreatedAt(Timestamp createdAt) {this.createdAt = createdAt;}

    @Override
    public String toString()
    {
        return "User{" +
                "userId=" + userId +
                ", fullName='" + fullName + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}