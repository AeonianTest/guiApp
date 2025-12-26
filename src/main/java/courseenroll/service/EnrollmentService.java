package courseenroll.service;

import courseenroll.db.IEnrollmentDAO;
import courseenroll.db.ICourseDAO;
import courseenroll.model.Enrollment;
import courseenroll.model.Course;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*
    Service class for managing enrollments
    Handles the validation of enrollment data and the addition to cart, confirmation, and export of enrollment history
*/
public class EnrollmentService
{
    private final IEnrollmentDAO enrollmentDAO;
    private final ICourseDAO courseDAO;

    public EnrollmentService(IEnrollmentDAO enrollmentDAO, ICourseDAO courseDAO)
    {
        this.enrollmentDAO = enrollmentDAO;
        this.courseDAO = courseDAO;
    }

    public List<Enrollment> getCartItems(int userId)
    {
        return enrollmentDAO.getCartItems(userId);
    }

    public String addToCart(int userId, long courseId, int seats, int hoursPerSession)
    {
        String validation = validateEnrollmentInputs(seats, hoursPerSession);
        if (validation != null) return validation;

        Optional<Course> courseOpt = courseDAO.findById(courseId);
        if (courseOpt.isEmpty()) return "Course not found";

        Course course = courseOpt.get();
        if (!isCourseAvailableForEnrollment(course.getDay())) 
        {
            return "Cannot enroll in courses on " + course.getDay() + " - date has passed";
        }

        // Check max seats per user per course (3 max)
        int currentSeats = enrollmentDAO.getTotalSeatsForUserCourse(userId, courseId);
        if (currentSeats + seats > 3) 
        {
            return "Cannot enroll for more than 3 seats per course. You have " + currentSeats + " seats, trying to add " + seats;
        }

        if (course.getEnrolledSeats() + seats > course.getTotalSeats())
        {
            return "Not enough available seats. Available: " + (course.getTotalSeats() - course.getEnrolledSeats()) + ", requested: " + seats;
        }

        // Calculate total value
        BigDecimal totalValue = course.getCourseFee()
            .multiply(BigDecimal.valueOf(hoursPerSession))
            .multiply(BigDecimal.valueOf(seats));

        Enrollment enrollment = new Enrollment(userId, courseId, seats, hoursPerSession, totalValue);
        int id = enrollmentDAO.addToCart(enrollment);
        
        return id > 0 ? null : "Failed to add to cart";
    }

    public String updateCartItem(int enrollmentId, int seats, int hoursPerSession)
    {
        String validation = validateEnrollmentInputs(seats, hoursPerSession);
        if (validation != null) return validation;

        // Get existing enrollment
        Optional<Enrollment> enrollOpt = enrollmentDAO.findById(enrollmentId);
        if (enrollOpt.isEmpty()) return "Enrollment not found";

        Enrollment enrollment = enrollOpt.get();
        if (!enrollment.isInCart()) return "Cannot update confirmed enrollment";

        Optional<Course> courseOpt = courseDAO.findById(enrollment.getCourseId());
        if (courseOpt.isEmpty()) return "Course not found";

        Course course = courseOpt.get();

        // Check max seats per user per course
        int currentSeats = enrollmentDAO.getTotalSeatsForUserCourse(enrollment.getUserId(), enrollment.getCourseId());
        int seatsToAdd = seats - enrollment.getSeats(); // Could be negative
        if (currentSeats + seatsToAdd > 3)
        {
            return "Cannot enroll for more than 3 seats per course";
        }

        int seatsToReserve = seatsToAdd;
        if (seatsToReserve > 0 && course.getEnrolledSeats() + seatsToReserve > course.getTotalSeats())
        {
            return "Not enough available seats";
        }

        // Calculate new total value
        BigDecimal totalValue = course.getCourseFee()
            .multiply(BigDecimal.valueOf(hoursPerSession))
            .multiply(BigDecimal.valueOf(seats));

        boolean success = enrollmentDAO.updateCartItem(enrollmentId, seats, hoursPerSession, totalValue);
        return success ? null : "Failed to update cart item";
    }

    public boolean removeFromCart(int enrollmentId)
    {
        return enrollmentDAO.removeFromCart(enrollmentId);
    }

    public boolean clearCart(int userId)
    {
        return enrollmentDAO.clearCart(userId);
    }

    public String confirmEnrollment(int enrollmentId, String confirmationCode)
    {
        if (!isValidConfirmationCode(confirmationCode))
        {
            return "Invalid confirmation code. Must be exactly 6 digits.";
        }

        Optional<Enrollment> enrollOpt = enrollmentDAO.findById(enrollmentId);
        if (enrollOpt.isEmpty()) return "Enrollment not found";

        Enrollment enrollment = enrollOpt.get();
        if (!enrollment.isInCart()) return "Enrollment already confirmed";

        Optional<Course> courseOpt = courseDAO.findById(enrollment.getCourseId());
        if (courseOpt.isEmpty()) return "Course not found";

        Course course = courseOpt.get();

        // Check date validation again
        if (!isCourseAvailableForEnrollment(course.getDay()))
        {
            return "Cannot confirm enrollment - course date has passed";
        }

        boolean success = enrollmentDAO.confirmEnrollment(enrollmentId, confirmationCode);
        if (!success) return "Failed to confirm enrollment";

        // Update course enrolled seats
        course.setEnrolledSeats(course.getEnrolledSeats() + enrollment.getSeats());
        courseDAO.update(course);

        return null; // Success
    }

    public List<Enrollment> getConfirmedEnrollments(int userId)
    {
        return enrollmentDAO.getConfirmedEnrollments(userId);
    }

    /* 
        Export enrollment history to a text file of a custom format 
        Currently written to the working directory
    */
    public String exportEnrollmentHistory(int userId, String username)
    {
        List<Enrollment> enrollments = getConfirmedEnrollments(userId);
        if (enrollments.isEmpty())
        {
            return "No enrollment history to export";
        }

        try
        {
            String filename = "history_" + username + ".txt";
            java.io.FileWriter writer = new java.io.FileWriter(filename);
            
            writer.write("Enrollment History for " + username + "\n");
            writer.write("Generated on: " + java.time.LocalDateTime.now() + "\n");
            writer.write("=" .repeat(30) + "\n\n");
            
            // Iterate through enrollments and write to file
            for (Enrollment enroll : enrollments)
            {
                Optional<Course> courseOpt = courseDAO.findById(enroll.getCourseId());
                if (courseOpt.isPresent())
                {
                    Course course = courseOpt.get();
                    writer.write("Enrollment ID: " + String.format("%04d", enroll.getEnrollmentId()) + "\n");
                    writer.write("Confirmed: " + enroll.getConfirmedAt() + "\n");
                    writer.write("Course: " + course.getTitle() + "\n");
                    writer.write("Location: " + course.getLocation() + "\n");
                    writer.write("Day: " + course.getDay() + "\n");
                    writer.write("Seats: " + enroll.getSeats() + "\n");
                    writer.write("Hours per Session: " + enroll.getHoursPerSession() + "\n");
                    writer.write("Total Hours: " + (enroll.getSeats() * enroll.getHoursPerSession()) + "\n");
                    writer.write("Total Value: $" + enroll.getTotalValue() + "\n");
                    writer.write("-" .repeat(30) + "\n");
                }
            }

            writer.close();
            return "History exported to " + filename;
        }
        catch (java.io.IOException ex)
        {
            return "Failed to export history: " + ex.getMessage();
        }
    }

    private String validateEnrollmentInputs(int seats, int hoursPerSession)
    {
        if (seats < 1 || seats > 3) return "Seats must be between 1 and 3";
        if (hoursPerSession < 1 || hoursPerSession > 3) return "Hours per session must be between 1 and 3";
        return null;
    }

    // Assuming and 6 digit code is valid for course
    private boolean isValidConfirmationCode(String code)
    {
        return code != null && code.matches("\\d{6}");
    }

    private boolean isCourseAvailableForEnrollment(String dayOfWeek)
    {
        LocalDate today = LocalDate.now();
        DayOfWeek todayDay = today.getDayOfWeek();
        
        // Convert day string to DayOfWeek Enum
        DayOfWeek courseDay = switch (dayOfWeek.toUpperCase()) {
            case "MON" -> DayOfWeek.MONDAY;
            case "TUE" -> DayOfWeek.TUESDAY;
            case "WED" -> DayOfWeek.WEDNESDAY;
            case "THU" -> DayOfWeek.THURSDAY;
            case "FRI" -> DayOfWeek.FRIDAY;
            case "SAT" -> DayOfWeek.SATURDAY;
            case "SUN" -> DayOfWeek.SUNDAY;
            default -> null;
        };
        
        if (courseDay == null) return false;
        
        // For simplicity, assuming one-week cycle starting Monday
        return courseDay.getValue() >= todayDay.getValue();
    }
}

