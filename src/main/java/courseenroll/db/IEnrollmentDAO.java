package courseenroll.db;

import courseenroll.model.Enrollment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/*
    Interface for the EnrollmentDAO class
    Handles the retrieval of cart items, confirmed enrollments, and admin functions
*/
public interface IEnrollmentDAO
{
    // Cart operations
    List<Enrollment> getCartItems(int userId);
    
    int addToCart(Enrollment enrollment);
    
    boolean updateCartItem(int enrollmentId, int seats, int hoursPerSession, BigDecimal totalValue);
    
    boolean removeFromCart(int enrollmentId);
    
    boolean clearCart(int userId);
    
    // Confirmation operations
    boolean confirmEnrollment(int enrollmentId, String confirmationCode);
    
    // History operations
    List<Enrollment> getConfirmedEnrollments(int userId);
    
    Optional<Enrollment> findById(int enrollmentId);
    
    // Validation operations
    int getTotalSeatsForUserCourse(int userId, long courseId);
    
    // Admin operations
    List<Enrollment> getAllConfirmedEnrollments();
}

