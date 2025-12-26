package courseenroll.db;

import courseenroll.model.Enrollment;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
    DAO class for managing enrollments
    Handles the retrieval of cart items, confirmed enrollments, and admin operations
    Provides methods for adding to cart, updating cart items, removing from cart, clearing cart, confirming enrollments etc.
*/
public class EnrollmentDAO implements IEnrollmentDAO
{
    private static final String SELECT_CART = "SELECT enrollment_id, user_id, course_id, seats, hours_per_session, total_value, status, confirmation_code, confirmed_at, created_at FROM enrollments WHERE user_id = ? AND status = 'CART' ORDER BY created_at";
    private static final String SELECT_CONFIRMED = "SELECT enrollment_id, user_id, course_id, seats, hours_per_session, total_value, status, confirmation_code, confirmed_at, created_at FROM enrollments WHERE user_id = ? AND status = 'CONFIRMED' ORDER BY confirmed_at DESC";
    private static final String SELECT_BY_ID = "SELECT enrollment_id, user_id, course_id, seats, hours_per_session, total_value, status, confirmation_code, confirmed_at, created_at FROM enrollments WHERE enrollment_id = ?";
    private static final String INSERT_CART = "INSERT INTO enrollments (user_id, course_id, seats, hours_per_session, total_value, status) VALUES (?, ?, ?, ?, ?, 'CART')";
    private static final String UPDATE_CART = "UPDATE enrollments SET seats = ?, hours_per_session = ?, total_value = ? WHERE enrollment_id = ? AND status = 'CART'";
    private static final String DELETE_CART = "DELETE FROM enrollments WHERE enrollment_id = ? AND status = 'CART'";
    private static final String CLEAR_CART = "DELETE FROM enrollments WHERE user_id = ? AND status = 'CART'";
    private static final String CONFIRM_ENROLLMENT = "UPDATE enrollments SET status = 'CONFIRMED', confirmation_code = ?, confirmed_at = CURRENT_TIMESTAMP WHERE enrollment_id = ? AND status = 'CART'";
    private static final String COUNT_USER_COURSE_SEATS = "SELECT COALESCE(SUM(seats), 0) FROM enrollments WHERE user_id = ? AND course_id = ? AND status = 'CONFIRMED'";
    private static final String SELECT_ALL_CONFIRMED = "SELECT enrollment_id, user_id, course_id, seats, hours_per_session, total_value, status, confirmation_code, confirmed_at, created_at FROM enrollments WHERE status = 'CONFIRMED' ORDER BY confirmed_at DESC";

    private Connection getConnection()
    {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public List<Enrollment> getCartItems(int userId)
    {
        List<Enrollment> list = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_CART))
        {
            ps.setInt(1, userId);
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
    public int addToCart(Enrollment enrollment)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(INSERT_CART, Statement.RETURN_GENERATED_KEYS))
        {
            ps.setInt(1, enrollment.getUserId());
            ps.setLong(2, enrollment.getCourseId());
            ps.setInt(3, enrollment.getSeats());
            ps.setInt(4, enrollment.getHoursPerSession());
            ps.setBigDecimal(5, enrollment.getTotalValue());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys())
            {
                if (keys.next())
                {
                    int id = keys.getInt(1);
                    enrollment.setEnrollmentId(id);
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
    public boolean updateCartItem(int enrollmentId, int seats, int hoursPerSession, BigDecimal totalValue)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(UPDATE_CART))
        {
            ps.setInt(1, seats);
            ps.setInt(2, hoursPerSession);
            ps.setBigDecimal(3, totalValue);
            ps.setInt(4, enrollmentId);
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean removeFromCart(int enrollmentId)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(DELETE_CART))
        {
            ps.setInt(1, enrollmentId);
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean clearCart(int userId)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(CLEAR_CART))
        {
            ps.setInt(1, userId);
            return ps.executeUpdate() >= 0;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean confirmEnrollment(int enrollmentId, String confirmationCode)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(CONFIRM_ENROLLMENT))
        {
            ps.setString(1, confirmationCode);
            ps.setInt(2, enrollmentId);
            return ps.executeUpdate() == 1;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Enrollment> getConfirmedEnrollments(int userId)
    {
        List<Enrollment> list = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_CONFIRMED))
        {
            ps.setInt(1, userId);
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
    public Optional<Enrollment> findById(int enrollmentId)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_ID))
        {
            ps.setInt(1, enrollmentId);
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
    public int getTotalSeatsForUserCourse(int userId, long courseId)
    {
        try (PreparedStatement ps = getConnection().prepareStatement(COUNT_USER_COURSE_SEATS))
        {
            ps.setInt(1, userId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt(1);
                }
            }
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
        }

        return 0;
    }

    @Override
    public List<Enrollment> getAllConfirmedEnrollments()
    {
        List<Enrollment> list = new ArrayList<>();

        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_ALL_CONFIRMED);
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

    // DB -> Enrollment object
    private Enrollment mapRow(ResultSet rs) throws SQLException
    {
        Enrollment e = new Enrollment();
        e.setEnrollmentId(rs.getInt("enrollment_id"));
        e.setUserId(rs.getInt("user_id"));
        e.setCourseId(rs.getLong("course_id"));
        e.setSeats(rs.getInt("seats"));
        e.setHoursPerSession(rs.getInt("hours_per_session"));
        e.setTotalValue(rs.getBigDecimal("total_value"));
        e.setStatus(rs.getString("status"));
        e.setConfirmationCode(rs.getString("confirmation_code"));
        e.setConfirmedAt(rs.getTimestamp("confirmed_at"));
        e.setCreatedAt(rs.getTimestamp("created_at"));

        return e;
    }
}

