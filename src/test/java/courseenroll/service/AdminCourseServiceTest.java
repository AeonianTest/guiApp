package courseenroll.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import courseenroll.db.ICourseDAO;
import courseenroll.model.Course;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCourseServiceTest
{
    @Mock
    private ICourseDAO courseDAO;

    private AdminCourseService adminCourseService;

    @BeforeEach
    void setUp()
    {
        adminCourseService = new AdminCourseService(courseDAO);
    }

    @Test
    void testAddCourse_DuplicateCourse_ReturnsErrorMessage()
    {
        String title = "Introduction to Java";
        String location = "Computer Lab A";
        String day = "Mon";
        BigDecimal courseFee = BigDecimal.valueOf(15.50);
        int totalSeats = 10;

        when(courseDAO.existsByTitleLocationDay(title, location, day)).thenReturn(true);

        String result = adminCourseService.addCourse(title, location, day, courseFee, totalSeats);

        assertEquals("A course with this title, location, and day already exists", result);
        verify(courseDAO).existsByTitleLocationDay(title, location, day);
        verify(courseDAO, never()).insert(any());
    }

    @Test
    void testAddCourse_UniqueCourse_Success()
    {
        String title = "Introduction to Java";
        String location = "Computer Lab A";
        String day = "Mon";
        BigDecimal courseFee = BigDecimal.valueOf(15.50);
        int totalSeats = 10;

        when(courseDAO.existsByTitleLocationDay(title, location, day)).thenReturn(false);
        when(courseDAO.insert(any(Course.class))).thenReturn(1L);

        String result = adminCourseService.addCourse(title, location, day, courseFee, totalSeats);

        assertNull(result);
        verify(courseDAO).existsByTitleLocationDay(title, location, day);
        verify(courseDAO).insert(any(Course.class));
    }
}

