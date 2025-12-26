package courseenroll.util;

import java.math.BigDecimal;

/*
    Utility class for validating admin course data
    Provides methods for validating course data and days
*/
public final class AdminValidationUtil
{
    private AdminValidationUtil() {}

    private static final String[] VALID_DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public static String validateCourseData(String title, String location, String day, BigDecimal courseFee, int totalSeats)
    {
        if (title == null || title.trim().isEmpty()) return "Course title is required";
        if (title.length() > 30) return "Course title must be at most 30 characters";

        if (location == null || location.trim().isEmpty()) return "Course location is required";
        if (location.length() > 30) return "Course location must be at most 30 characters";

        if (day == null || day.trim().isEmpty()) return "Course day is required";
        if (!isValidDay(day)) return "Course day must be one of: Mon, Tue, Wed, Thu, Fri, Sat, Sun";

        if (courseFee == null || courseFee.compareTo(BigDecimal.ZERO) <= 0) return "Course fee must be a positive number";
        if (courseFee.compareTo(BigDecimal.valueOf(100)) > 0) return "Course fee must be between 1 and 100";
        if (totalSeats < 1 || totalSeats > 100) return "Total seats must be between 1 and 100";

        return null;
    }

    public static boolean isValidDay(String day)
    {
        if (day == null) return false;
        
        for (String validDay : VALID_DAYS)
        {
            if (validDay.equals(day))
            {
                return true;
            }
        }
        return false;
    }

    public static String validateCourseTitle(String title)
    {
        if (title == null || title.trim().isEmpty()) return "Course title is required";
        if (title.length() > 30) return "Course title must be at most 30 characters";
        return null;
    }

    public static String validateCourseLocation(String location)
    {
        if (location == null || location.trim().isEmpty()) return "Course location is required";
        if (location.length() > 30) return "Course location must be at most 30 characters";
        return null;
    }

    public static String validateCourseFee(BigDecimal courseFee)
    {
        if (courseFee == null || courseFee.compareTo(BigDecimal.ZERO) <= 0) 
            return "Course fee must be a positive number";
        if (courseFee.compareTo(BigDecimal.valueOf(100)) > 0) 
            return "Course fee must be between 1 and 100";
        return null;
    }

    public static String validateTotalSeats(int totalSeats)
    {
        if (totalSeats < 1 || totalSeats > 100) 
            return "Total seats must be between 1 and 100";
        return null;
    }

    public static String[] getValidDays()
    {
        return VALID_DAYS.clone();
    }
}
