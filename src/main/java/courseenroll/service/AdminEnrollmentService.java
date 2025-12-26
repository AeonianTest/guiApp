package courseenroll.service;

import courseenroll.db.IEnrollmentDAO;
import courseenroll.db.ICourseDAO;
import courseenroll.db.IUserDAO;
import courseenroll.model.Enrollment;
import courseenroll.model.Course;
import courseenroll.model.User;

import java.util.List;
import java.util.Optional;

/*
    Service class for managing enrollments for admin users
    Handles the retrieval of all confirmed enrollments, user enrollments, and course details
    Provides statistics for the admin dashboard
*/
public class AdminEnrollmentService
{
    private final IEnrollmentDAO enrollmentDAO;
    private final ICourseDAO courseDAO;
    private final IUserDAO userDAO;

    public AdminEnrollmentService(IEnrollmentDAO enrollmentDAO, ICourseDAO courseDAO, IUserDAO userDAO)
    {
        this.enrollmentDAO = enrollmentDAO;
        this.courseDAO = courseDAO;
        this.userDAO = userDAO;
    }

    public List<Enrollment> getAllConfirmedEnrollments()
    {
        return enrollmentDAO.getAllConfirmedEnrollments();
    }

    public List<Enrollment> getUserEnrollments(int userId)
    {
        return enrollmentDAO.getConfirmedEnrollments(userId);
    }

    public Optional<User> getUserForEnrollment(int userId)
    {
        return userDAO.findByUserId(userId);
    }

    // Get course details for an enrollment
    public Optional<Course> getCourseForEnrollment(long courseId)
    {
        return courseDAO.findById(courseId);
    }

    public EnrollmentStats getEnrollmentStats()
    {
        List<Enrollment> allEnrollments = getAllConfirmedEnrollments();
        
        int totalEnrollments = allEnrollments.size();
        int totalUsers = (int) allEnrollments.stream()
                .mapToInt(Enrollment::getUserId)
                .distinct()
                .count();
        double totalValue = allEnrollments.stream()
                .mapToDouble(enroll -> enroll.getTotalValue().doubleValue())
                .sum();
        int totalSeats = allEnrollments.stream()
                .mapToInt(Enrollment::getSeats)
                .sum();     
        int totalHours = allEnrollments.stream()
                .mapToInt(enroll -> enroll.getSeats() * enroll.getHoursPerSession())
                .sum();

        return new EnrollmentStats(totalEnrollments, totalUsers, totalValue, totalSeats, totalHours);
    }

    // Helper class for enrollment stats
    public static class EnrollmentStats
    {
        private final int totalEnrollments;
        private final int totalUsers;
        private final double totalValue;
        private final int totalSeats;
        private final int totalHours;

        public EnrollmentStats(int totalEnrollments, int totalUsers, double totalValue, int totalSeats, int totalHours)
        {
            this.totalEnrollments = totalEnrollments;
            this.totalUsers = totalUsers;
            this.totalValue = totalValue;
            this.totalSeats = totalSeats;
            this.totalHours = totalHours;
        }

        public int getTotalEnrollments() { return totalEnrollments; }
        public int getTotalUsers() { return totalUsers; }
        public double getTotalValue() { return totalValue; }
        public int getTotalSeats() { return totalSeats; }
        public int getTotalHours() { return totalHours; }
    }
}

