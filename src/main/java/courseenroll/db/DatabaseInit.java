package courseenroll.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/*
    Utility class for startup and seeding of the database
    Reads the schema.sql file and seeds the database with the default data
*/
public final class DatabaseInit
{
    private DatabaseInit() {}

    private static final String SELECT_ADMIN = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
    private static final String SELECT_COURSES = "SELECT COUNT(*) FROM courses";
    private static final String INSERT_COURSES = "INSERT INTO courses (title, location, day, course_fee, enrolled_seats, total_seats, is_enabled) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String INSERT_USERS = "INSERT INTO users (full_name, username, email, password_hash, is_admin) VALUES (?, ?, ?, ?, ?)";

    // Run schema creation and seeding
    public static void run()
    {
        String ddl = readResource("/schema.sql");

        if (ddl == null || ddl.isEmpty())
        {
            System.err.println("DatabaseInit: schema.sql not found/empty");
            return;
        }

        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null)
        {
            System.err.println("DatabaseInit: No DB connection available");
            return;
        }
        try (Statement st = conn.createStatement())
        {
            for (String stmt : ddl.split(";"))
            {
                String sql = stmt.trim();
                if (sql.isEmpty())
                {
                    continue;
                }
                st.execute(sql);
            }
            
            System.out.println("DatabaseInit: schema applied");
        }
        catch (SQLException ex)
        {
            System.err.println("DatabaseInit: error applying schema");
            ex.printStackTrace();
        }

        seedCoursesIfEmpty(conn);
        seedAdminUserIfNotExists(conn);
    }

    private static String readResource(String path)
    {
        try (InputStream in = DatabaseInit.class.getResourceAsStream(path))
        {
            if (in == null)
            {
                return null;
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
            {
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null)
                {
                    sb.append(line).append('\n');
                }

                return sb.toString();
            }
        }
        catch (IOException ex)
        {
            return null;
        }
    }

    // Reading courses.csv into the database
    private static void seedCoursesIfEmpty(Connection conn)
    {
        try (Statement st = conn.createStatement())
        {
            try (ResultSet rs = st.executeQuery(SELECT_COURSES))
            {
                if (rs.next())
                {
                    long count = rs.getLong(1);
                    if (count > 0)
                    {
                        System.out.println("DatabaseInit: courses already seeded (" + count + ")");
                        return;
                    }
                }
            }
        }
        catch (SQLException ex)
        {
            System.err.println("DatabaseInit: could not count courses");
            ex.printStackTrace();
            return;
        }

        try (InputStream in = DatabaseInit.class.getResourceAsStream("/courses.csv"))
        {
            if (in == null)
            {
                System.err.println("DatabaseInit: courses.csv not found");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
            {
                // Skip header
                String line = reader.readLine();
                int inserted = 0;

                try (PreparedStatement ps = conn.prepareStatement(INSERT_COURSES))
                {
                    while ((line = reader.readLine()) != null)
                    {
                        line = line.trim();
                        if (line.isEmpty())
                        {
                            continue;
                        }

                        String[] parts = line.split(",");
                        if (parts.length < 6)
                        {
                            continue;
                        }

                        String title = parts[0].trim();
                        String location = parts[1].trim();
                        String day = parts[2].trim();
                        String feeStr = parts[3].trim();
                        String enrolledStr = parts[4].trim();
                        String totalStr = parts[5].trim();

                        try
                        {
                            double fee = Double.parseDouble(feeStr);
                            int enrolled = Integer.parseInt(enrolledStr);
                            int total = Integer.parseInt(totalStr);

                            ps.setString(1, title);
                            ps.setString(2, location);
                            ps.setString(3, day);
                            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(fee));
                            ps.setInt(5, enrolled);
                            ps.setInt(6, total);
                            ps.setBoolean(7, true);
                            ps.addBatch();
                            inserted++;
                        }
                        catch (NumberFormatException nfex)
                        {
                            // SKIP BAD DATA
                        }
                    }
                    if (inserted > 0)
                    {
                        ps.executeBatch();
                    }
                }

                System.out.println("DatabaseInit: seeded courses from CSV rows=" + inserted);
            }
        }
        catch (IOException | SQLException ex)
        {
            System.err.println("DatabaseInit: error seeding courses from CSV");
            ex.printStackTrace();
        }
    }

    // Admin User Seeding
    private static void seedAdminUserIfNotExists(Connection conn)
    {
        try (Statement st = conn.createStatement())
        {
            try (ResultSet rs = st.executeQuery(SELECT_ADMIN))
            {
                if (rs.next())
                {
                    long count = rs.getLong(1);
                    if (count > 0)
                    {
                        System.out.println("DatabaseInit: admin user already exists");
                        return;
                    }
                }
            }
        }
        catch (SQLException ex)
        {
            System.err.println("DatabaseInit: could not check for admin user");
            ex.printStackTrace();

            return;
        }

        try
        {
            /*
                Hash the admin password: Admin654!@
                I would use env variables to load the password in a more real scenerio
                But for demonstration purposes, I'm using a hardcoded password
            */
            String adminPasswordHash = courseenroll.util.HashUtil.sha256("Admin654!@");
            if (adminPasswordHash == null)
            {
                System.err.println("DatabaseInit: problem hashing admin password");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(INSERT_USERS))
            {
                ps.setString(1, "System Administrator");
                ps.setString(2, "admin");
                ps.setString(3, "admin@courseenroll.com");
                ps.setString(4, adminPasswordHash);
                ps.setBoolean(5, true);
                
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0)
                {
                    System.out.println("DatabaseInit: admin user seeded successfully");
                }
                else
                {
                    System.err.println("DatabaseInit: failed to seed admin user");
                }
            }
        }
        catch (SQLException ex)
        {
            System.err.println("DatabaseInit: error seeding admin user");
            ex.printStackTrace();
        }
    }
}
