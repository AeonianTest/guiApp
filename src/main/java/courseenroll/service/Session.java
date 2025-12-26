package courseenroll.service;

import courseenroll.model.User;
import courseenroll.model.Course;

/*
    Manage the current state of the session of the application, ie who is currently logged in (or not)
    Provides methods for setting and getting the current user and the editing course
*/
public final class Session
{
    private static User currentUser;
    private static Course editingCourse;

    private Session() {}

    public static void setCurrentUser(User user)
    {
        currentUser = user;
    }

    public static User getCurrentUser()
    {
        return currentUser;
    }

    public static void setEditingCourse(Course course)
    {
        editingCourse = course;
    }

    public static Course getEditingCourse()
    {
        return editingCourse;
    }

    public static void clear()
    {
        currentUser = null;
        editingCourse = null;
    }
}


