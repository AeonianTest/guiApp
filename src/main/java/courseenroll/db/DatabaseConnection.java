package courseenroll.db;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
    Singleton class for managing the database connection
    Handles the creation and reuse of the database connection
    Loads credentials from .env file
*/
public class DatabaseConnection
{
    private static DatabaseConnection instance;
    private Connection connection;

    // Load from .env with fallback to system env and defaults
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();
    private static final String URL = firstNonEmpty(
            DOTENV.get("DB_URL"),
            System.getenv("DB_URL"),
            "jdbc:mysql://localhost:3306/courseenrolldb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    );
    private static final String USERNAME = firstNonEmpty(
            DOTENV.get("DB_USER"),
            System.getenv("DB_USER"),
            "root"
    );
    private static final String PASSWORD = firstNonEmpty(
            DOTENV.get("DB_PASSWORD"),
            System.getenv("DB_PASSWORD"),
            ""
    );

    private DatabaseConnection()
    {
        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");

            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            if (this.connection != null && this.connection.isValid(2))
            {
                System.out.println("Database connection established successfully! URL=" + sanitizeUrl(URL)); // TEMP DEBUG
            }
            else
            {
                System.err.println("Database connection established but failed validity check.");
            }

        }
        catch (ClassNotFoundException ex)
        {
            System.err.println("MySQL JDBC Driver not found!");
            ex.printStackTrace();
        }
        catch (SQLException ex)
        {
            System.err.println("Failed to establish database connection!");
            ex.printStackTrace();
        }
    }

    // Control object access
    public static DatabaseConnection getInstance()
    {
        if (instance == null)
        {
            synchronized (DatabaseConnection.class)
            {
                if (instance == null)
                {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    // Control db connection access
    public Connection getConnection()
    {
        try
        {
            if (connection == null || connection.isClosed())
            {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            }
        }
        catch (SQLException ex)
        {
            System.err.println("Error checking/reestablishing connection!");
            ex.printStackTrace();
        }
        return connection;
    }

    public void closeConnection()
    {
        if (connection != null)
        {
            try
            {
                connection.close();
                System.out.println("Database connection closed.");
            }
            catch (SQLException ex)
            {
                System.err.println("Error closing database connection!");
                ex.printStackTrace();
            }
        }
    }

    public boolean testConnection()
    {
        try
        {
            if (connection == null || connection.isClosed())
            {
                return false;
            }
            return connection.isValid(2);
        }
        catch (SQLException ex)
        {
            return false;
        }
    }

    private String sanitizeUrl(String url)
    {
        try
        {
            int idx = url.indexOf("?");
            return idx > 0 ? url.substring(0, idx) : url;
        }
        catch (Exception ex)
        {
            return "jdbc:mysql://<hidden>";
        }
    }

    private static String firstNonEmpty(String option1, String option2, String fallback)
    {
        if (option1 != null && !option1.isBlank()) return option1;
        if (option2 != null && !option2.isBlank()) return option2;

        return fallback;
    }
}