package courseenroll.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/*
    Represents an enrollment of a student in a course
    Doubles as a persistent cart for all students enrolling in a course by managing Enum State
        (IE: Non-existence -> CART -> CONFIRMED)
    By its properties, it can be identified to any student
*/
public class Enrollment
{
    private int enrollmentId;
    private int userId;
    private long courseId;
    private int seats;
    private int hoursPerSession;
    private BigDecimal totalValue;
    private String status; // ENUM: CART, CONFIRMED
    private String confirmationCode;
    private Timestamp confirmedAt;
    private Timestamp createdAt;

    // Constructors
    public Enrollment() {}

    public Enrollment(int userId, long courseId, int seats, int hoursPerSession, BigDecimal totalValue)
    {
        this.userId = userId;
        this.courseId = courseId;
        this.seats = seats;
        this.hoursPerSession = hoursPerSession;
        this.totalValue = totalValue;
        this.status = "CART";
    }

    // Getters & Setters
    public int getEnrollmentId() { return enrollmentId; }

    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public int getUserId() { return userId; }

    public void setUserId(int userId) { this.userId = userId; }

    public long getCourseId() { return courseId; }

    public void setCourseId(long courseId) { this.courseId = courseId; }

    public int getSeats() { return seats; }

    public void setSeats(int seats) { this.seats = seats; }

    public int getHoursPerSession() { return hoursPerSession; }

    public void setHoursPerSession(int hoursPerSession) { this.hoursPerSession = hoursPerSession; }

    public BigDecimal getTotalValue() { return totalValue; }

    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public String getConfirmationCode() { return confirmationCode; }

    public void setConfirmationCode(String confirmationCode) { this.confirmationCode = confirmationCode; }

    public Timestamp getConfirmedAt() { return confirmedAt; }

    public void setConfirmedAt(Timestamp confirmedAt) { this.confirmedAt = confirmedAt; }

    public Timestamp getCreatedAt() { return createdAt; }

    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean isInCart() { return "CART".equals(status); }

    public boolean isConfirmed() { return "CONFIRMED".equals(status); }
}

