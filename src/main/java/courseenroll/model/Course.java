package courseenroll.model;

import java.math.BigDecimal;

/*
    Represents a course that can be enrolled in by a student
    Loaded from csv file at initialisation into the database
*/
public class Course
{
    private Long id;
    private String title;
    private String location;
    private String day; // ENUM: Mon, Tue, Wed, Thu, Fri, Sat, Sun
    private BigDecimal courseFee;
    private int enrolledSeats;
    private int totalSeats;
    private boolean isEnabled;

    // Getters and Setters
    public Long getId() {return id;}

    public void setId(Long id) {this.id = id;}

    public String getTitle() {return title;}

    public void setTitle(String title) {this.title = title;}

    public String getLocation() {return location;}

    public void setLocation(String location) {this.location = location;}

    public String getDay() {return day;}

    public void setDay(String day) {this.day = day;}

    public BigDecimal getCourseFee() {return courseFee;}

    public void setCourseFee(BigDecimal courseFee) {this.courseFee = courseFee;}

    public int getEnrolledSeats() {return enrolledSeats;}

    public void setEnrolledSeats(int enrolledSeats) {this.enrolledSeats = enrolledSeats;}

    public int getTotalSeats() {return totalSeats;}

    public void setTotalSeats(int totalSeats) {this.totalSeats = totalSeats;}

    public boolean isEnabled() {return isEnabled;}

    public void setEnabled(boolean enabled) {this.isEnabled = enabled;}

    // Helper Methods
    public int getAvailableSeats() 
    {
        return totalSeats - enrolledSeats;
    }

    public boolean isAvailableForEnrollment() 
    {
        return isEnabled && getAvailableSeats() > 0;
    }
}

