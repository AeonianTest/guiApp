package courseenroll.db;

import courseenroll.model.Course;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
    Interface for the CourseDAO class
    Provides methods for retrieving courses by ID, all courses, courses by day, and admin operations
*/
public interface ICourseDAO
{
    // Read operations
    Optional<Course> findById(long id);

    List<Course> findAll();

    List<Course> findByDay(String day);

    // Admin operations
    List<Course> findAllForAdmin();

    Map<String, List<Course>> findAllGroupedByTitle();

    boolean setCourseEnabled(long courseId, boolean enabled);

    boolean existsByTitleLocationDay(String title, String location, String day);

    // CRUD operations
    long insert(Course course);

    boolean update(Course course);

    boolean delete(long id);
}

