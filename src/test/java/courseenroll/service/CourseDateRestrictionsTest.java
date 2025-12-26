package courseenroll.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import courseenroll.db.ICourseDAO;
import courseenroll.db.IEnrollmentDAO;
import courseenroll.model.Course;
import courseenroll.model.Enrollment;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseDateRestrictionsTest
{
    @Mock
    private ICourseDAO courseDAO;

    @Mock
    private IEnrollmentDAO enrollmentDAO;

    private EnrollmentService enrollmentService;

    @BeforeEach
    void setUp()
    {
        enrollmentService = new EnrollmentService(enrollmentDAO, courseDAO);
    }

    @Test
    void testAddToCart_CourseDatePassed_ReturnsErrorMessage()
    {
        int userId = 1;
        long courseId = 1L;
        int seats = 2;
        int hoursPerSession = 2;

        // Create a course for yesterday (should be unavailable)
        String yesterdayDay = getYesterdayDayOfWeek();
        Course course = createTestCourse(courseId, "Test Course", yesterdayDay, 10, 10);

        when(courseDAO.findById(courseId)).thenReturn(Optional.of(course));

        String result = enrollmentService.addToCart(userId, courseId, seats, hoursPerSession);

        assertEquals("Cannot enroll in courses on " + yesterdayDay + " - date has passed", result);
        verify(courseDAO).findById(courseId);
        verify(enrollmentDAO, never()).addToCart(any(Enrollment.class));
    }

    @Test
    void testAddToCart_CourseDateToday_Success()
    {
        int userId = 1;
        long courseId = 1L;
        int seats = 2;
        int hoursPerSession = 2;

        // Create a course for today (should be available)
        String todayDay = getTodayDayOfWeek();
        Course course = createTestCourse(courseId, "Test Course", todayDay, 10, 10);

        when(courseDAO.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentDAO.getTotalSeatsForUserCourse(userId, courseId)).thenReturn(0);
        when(enrollmentDAO.addToCart(any())).thenReturn(1);

        String result = enrollmentService.addToCart(userId, courseId, seats, hoursPerSession);

        assertNull(result);
        verify(courseDAO).findById(courseId);
        verify(enrollmentDAO).addToCart(any(Enrollment.class));
    }

    @Test
    void testAddToCart_CourseDateTomorrow_Success()
    {
        int userId = 1;
        long courseId = 1L;
        int seats = 2;
        int hoursPerSession = 2;

        // Create a course for tomorrow (should be available)
        String tomorrowDay = getTomorrowDayOfWeek();
        Course course = createTestCourse(courseId, "Test Course", tomorrowDay, 10, 10);

        when(courseDAO.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentDAO.getTotalSeatsForUserCourse(userId, courseId)).thenReturn(0);
        when(enrollmentDAO.addToCart(any())).thenReturn(1);

        String result = enrollmentService.addToCart(userId, courseId, seats, hoursPerSession);

        assertNull(result);
        verify(courseDAO).findById(courseId);
        verify(enrollmentDAO).addToCart(any(Enrollment.class));
    }

    // Helper methods to get day of week strings
    private String getTodayDayOfWeek()
    {
        return getDayOfWeekString(LocalDate.now().getDayOfWeek());
    }

    private String getYesterdayDayOfWeek()
    {
        return getDayOfWeekString(LocalDate.now().minusDays(1).getDayOfWeek());
    }

    private String getTomorrowDayOfWeek()
    {
        return getDayOfWeekString(LocalDate.now().plusDays(1).getDayOfWeek());
    }

    private String getDayOfWeekString(DayOfWeek dayOfWeek)
    {
        return switch (dayOfWeek)
        {
            case MONDAY -> "Mon";
            case TUESDAY -> "Tue";
            case WEDNESDAY -> "Wed";
            case THURSDAY -> "Thu";
            case FRIDAY -> "Fri";
            case SATURDAY -> "Sat";
            case SUNDAY -> "Sun";
        };
    }

    private Course createTestCourse(long id, String title, String day, int courseFee, int totalSeats)
    {
        Course course = new Course();
        course.setId(id);
        course.setTitle(title);
        course.setLocation("Test Location");
        course.setDay(day);
        course.setCourseFee(BigDecimal.valueOf(courseFee));
        course.setEnrolledSeats(0);
        course.setTotalSeats(totalSeats);
        course.setEnabled(true);

        return course;
    }
}

