package courseenroll.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import courseenroll.db.ICourseDAO;
import courseenroll.db.IEnrollmentDAO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfirmationCodeValidationTest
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
    void testConfirmEnrollment_InvalidConfirmationCode_ReturnsErrorMessage()
    {
        int enrollmentId = 1;
        String invalidCode = "12345"; // Only 5 digits, should be 6

        String result = enrollmentService.confirmEnrollment(enrollmentId, invalidCode);

        assertEquals("Invalid confirmation code. Must be exactly 6 digits.", result);
        verify(enrollmentDAO, never()).findById(anyInt());
    }

    @Test
    void testConfirmEnrollment_ConfirmationCodeWithLetters_ReturnsErrorMessage()
    {
        int enrollmentId = 1;
        String invalidCode = "12345a"; // Contains letter

        String result = enrollmentService.confirmEnrollment(enrollmentId, invalidCode);

        assertEquals("Invalid confirmation code. Must be exactly 6 digits.", result);
        verify(enrollmentDAO, never()).findById(anyInt());
    }
}