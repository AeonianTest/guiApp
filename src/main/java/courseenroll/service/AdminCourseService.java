package courseenroll.service;

import courseenroll.db.ICourseDAO;
import courseenroll.model.Course;
import courseenroll.util.AdminValidationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
    Service class for managing courses for admin users
    Handles the retrieval of all courses and the enabling/disabling of courses
    Provides methods for adding and updating courses
*/
public class AdminCourseService
{
    private final ICourseDAO courseDAO;

    public AdminCourseService(ICourseDAO courseDAO)
    {
        this.courseDAO = courseDAO;
    }

    // Get all courses including disabled ones
    public List<Course> getAllCoursesForAdmin()
    {
        return courseDAO.findAllForAdmin();
    }

    // Get courses grouped by title for admin view
    public Map<String, List<Course>> getCoursesGroupedByTitle()
    {
        return courseDAO.findAllGroupedByTitle();
    }

    // Enable or disable a course
    public boolean setCourseEnabled(long courseId, boolean enabled)
    {
        return courseDAO.setCourseEnabled(courseId, enabled);
    }

    public String addCourse(String title, String location, String day, BigDecimal courseFee, int totalSeats)
    {
        String validationError = AdminValidationUtil.validateCourseData(title, location, day, courseFee, totalSeats);
        if (validationError != null)
        {
            return validationError;
        }

        if (courseDAO.existsByTitleLocationDay(title, location, day))
        {
            return "A course with this title, location, and day already exists";
        }

        // Create and insert course
        Course course = new Course();
        course.setTitle(title);
        course.setLocation(location);
        course.setDay(day);
        course.setCourseFee(courseFee);
        course.setEnrolledSeats(0); // New courses start with 0 enrolled seats
        course.setTotalSeats(totalSeats);
        course.setEnabled(true); // New courses are enabled by default

        long courseId = courseDAO.insert(course);
        return courseId > 0 ? null : "Failed to add course";
    }

    public String updateCourse(long courseId, String title, String location, String day, BigDecimal courseFee, int totalSeats, boolean enabled)
    {
        Optional<Course> existingCourseOpt = courseDAO.findById(courseId);
        if (existingCourseOpt.isEmpty())
        {
            return "Course not found";
        }

        Course existingCourse = existingCourseOpt.get();
        String validationError = AdminValidationUtil.validateCourseData(title, location, day, courseFee, totalSeats);
        if (validationError != null)
        {
            return validationError;
        }

        // Checking for duplicates (excluding the current course)
        if (courseDAO.existsByTitleLocationDay(title, location, day))
        {
            if (!title.equals(existingCourse.getTitle()) || 
                !location.equals(existingCourse.getLocation()) || 
                !day.equals(existingCourse.getDay()))
            {
                return "A course with this title, location, and day already exists";
            }
        }

        // Update course
        existingCourse.setTitle(title);
        existingCourse.setLocation(location);
        existingCourse.setDay(day);
        existingCourse.setCourseFee(courseFee);
        existingCourse.setTotalSeats(totalSeats);
        existingCourse.setEnabled(enabled);

        boolean success = courseDAO.update(existingCourse);
        return success ? null : "Failed to update course";
    }

    public boolean deleteCourse(long courseId)
    {
        return courseDAO.delete(courseId);
    }

}

