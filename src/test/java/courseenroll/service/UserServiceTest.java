package courseenroll.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import courseenroll.db.IUserDAO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest
{
    @Mock
    private IUserDAO userDAO;

    private UserService userService;

    @BeforeEach
    void setUp()
    {
        userService = new UserService(userDAO);
    }

    @Test
    void testValidateSignup_UsernameAlreadyTaken_ReturnsErrorMessage()
    {
        String fullName = "John Doe";
        String username = "johndoe";
        String email = "john@example.com";
        String password = "Password123!";

        when(userDAO.isUsernameTaken(username)).thenReturn(true);

        String result = userService.validateSignup(fullName, username, email, password);

        assertEquals("Username already taken", result);
        verify(userDAO).isUsernameTaken(username);
    }

    @Test
    void testValidateSignup_PasswordMissingSpecialCharacter_ReturnsErrorMessage()
    {
        String fullName = "John Doe";
        String username = "johndoe";
        String email = "john@example.com";
        String password = "Password123"; // No special character

        String result = userService.validateSignup(fullName, username, email, password);

        assertEquals("Password must contain a special character", result);
    }

    @Test
    void testValidateSignup_InvalidEmail_ReturnsErrorMessage()
    {
        String fullName = "John Doe";
        String username = "johndoe";
        String email = "invalid-email"; // Invalid email format
        String password = "Password123!";

        String result = userService.validateSignup(fullName, username, email, password);

        assertEquals("Invalid email", result);
        verify(userDAO, never()).isUsernameTaken(any());
        verify(userDAO, never()).isEmailTaken(any());
    }
}