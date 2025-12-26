package courseenroll.db;

import courseenroll.model.Course;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/*
    DAO class for managing courses
    Handles the retrieval of courses by ID, all courses, courses by day, and admin operations
    Provides methods for checking for duplicates, inserting, updating, and deleting courses
*/
public class CourseDAO implements ICourseDAO
{
    private static final String SELECT_BY_ID = "SELECT id, title, location, day, course_fee, enrolled_seats, total_seats, is_enabled FROM courses WHERE id = ?";
    private static final String SELECT_ALL = "SELECT id, title, location, day, course_fee, enrolled_seats, total_seats, is_enabled FROM courses WHERE is_enabled = TRUE ORDER BY title, day";
    private static final String SELECT_BY_DAY = "SELECT id, title, location, day, course_fee, enrolled_seats, total_seats, is_enabled FROM courses WHERE day = ? AND is_enabled = TRUE ORDER BY title";
    private static final String SELECT_ALL_FOR_ADMIN = "SELECT id, title, location, day, course_fee, enrolled_seats, total_seats, is_enabled FROM courses ORDER BY title, day";
    private static final String SELECT_EXISTS_BY_TITLE_LOCATION_DAY = "SELECT COUNT(*) FROM courses WHERE title = ? AND location = ? AND day = ?";
    private static final String UPDATE_ENABLED = "UPDATE courses SET is_enabled = ? WHERE id = ?";
    private static final String INSERT = "INSERT INTO courses (title, location, day, course_fee, enrolled_seats, total_seats, is_enabled) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE courses SET title = ?, location = ?, day = ?, course_fee = ?, enrolled_seats = ?, total_seats = ?, is_enabled = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM courses WHERE id = ?";

    private Connection getConnection()
    {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public Optional<Course> findById(long id)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_ID))
        {
            ps.setLong(1, id);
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
    public List<Course> findAll()
    {
        List<Course> list = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                list.add(mapRow(rs));
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return list;
    }

    @Override
    public List<Course> findByDay(String day)
    {
        List<Course> list = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_DAY))
        {
            ps.setString(1, day);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    list.add(mapRow(rs));
                }
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return list;
    }

    @Override
    public List<Course> findAllForAdmin()
    {
        List<Course> list = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_ALL_FOR_ADMIN);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                list.add(mapRow(rs));
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return list;
    }

    @Override
    public Map<String, List<Course>> findAllGroupedByTitle()
    {
        List<Course> allCourses = findAllForAdmin();
        return allCourses.stream()
                .collect(Collectors.groupingBy(Course::getTitle));
    }

    @Override
    public boolean setCourseEnabled(long courseId, boolean enabled)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(UPDATE_ENABLED))
        {
            ps.setBoolean(1, enabled);
            ps.setLong(2, courseId);
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean existsByTitleLocationDay(String title, String location, String day)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_EXISTS_BY_TITLE_LOCATION_DAY))
        {
            ps.setString(1, title);
            ps.setString(2, location);
            ps.setString(3, day);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1) > 0;
                }
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }
        
        return false;
    }

    @Override
    public long insert(Course course)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS))
        {
            bindCourse(ps, course);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys())
            {
                if (keys.next())
                {
                    long id = keys.getLong(1);
                    course.setId(id);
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
    public boolean update(Course course)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(UPDATE))
        {
            bindCourse(ps, course);
            ps.setLong(8, course.getId());
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(long id)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(DELETE))
        {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    // Course object -> DB
    private void bindCourse(PreparedStatement ps, Course c) throws SQLException
    {
        ps.setString(1, c.getTitle());
        ps.setString(2, c.getLocation());
        ps.setString(3, c.getDay());
        ps.setBigDecimal(4, c.getCourseFee() != null ? c.getCourseFee() : BigDecimal.ZERO);
        ps.setInt(5, c.getEnrolledSeats());
        ps.setInt(6, c.getTotalSeats());
        ps.setBoolean(7, c.isEnabled());
    }

    // DB -> Course object
    private Course mapRow(ResultSet rs) throws SQLException
    {
        Course c = new Course();
        c.setId(rs.getLong("id"));
        c.setTitle(rs.getString("title"));
        c.setLocation(rs.getString("location"));
        c.setDay(rs.getString("day"));
        c.setCourseFee(rs.getBigDecimal("course_fee"));
        c.setEnrolledSeats(rs.getInt("enrolled_seats"));
        c.setTotalSeats(rs.getInt("total_seats"));
        c.setEnabled(rs.getBoolean("is_enabled"));
        
        return c;
    }
}

