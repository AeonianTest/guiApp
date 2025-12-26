package courseenroll.service;

import courseenroll.db.ICourseDAO;
import courseenroll.model.Course;

import java.util.List;
import java.util.Optional;

/*
    Service class for managing courses
    Handles the retrieval of all courses and a single course by ID
*/
public class CourseService
{
    private final ICourseDAO courseDAO;

    public CourseService(ICourseDAO courseDAO)
    {
        this.courseDAO = courseDAO;
    }

    public List<Course> getAllCourses()
    {
        return courseDAO.findAll();
    }

    public Optional<Course> findById(long courseId)
    {
        return courseDAO.findById(courseId);
    }
}

