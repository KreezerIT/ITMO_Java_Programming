package ServicesTests;

import Application.Services.AccountServiceImpl;
import Application.Services.AuthenticationServiceImpl;
import Core.Exceptions.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private AccountServiceImpl accountServiceImpl;

    private AuthenticationServiceImpl authenticationServiceImpl;

    @BeforeEach
    void setUp() {
        authenticationServiceImpl = new AuthenticationServiceImpl("admin123", accountServiceImpl);
    }

    @Test
    void constructor_ShouldThrowException_WhenAdminPasswordIsNull() {
        Exception exception = assertThrows(InvalidInputException.class, () ->
                new AuthenticationServiceImpl(null, accountServiceImpl));

        assertEquals("The input 'null' is invalid: The admin password cannot be null or empty.", exception.getMessage());
    }

    @Test
    void constructor_ShouldThrowException_WhenAdminPasswordIsEmpty() {
        Exception exception = assertThrows(InvalidInputException.class, () ->
                new AuthenticationServiceImpl("", accountServiceImpl));

        assertEquals("The input '' is invalid: The admin password cannot be null or empty.", exception.getMessage());
    }

    @Test
    void authenticateUser_ShouldCallVerifyPin_OnAccountService() throws SQLException {
        when(accountServiceImpl.verifyPin("12345678901234567890", "1234")).thenReturn(true);

        boolean result = authenticationServiceImpl.authenticateUser("12345678901234567890", "1234");

        assertTrue(result);
        verify(accountServiceImpl, times(1)).verifyPin("12345678901234567890", "1234");
    }

    @Test
    void authenticateAdmin_ShouldReturnTrue_WhenPasswordMatches() {
        AuthenticationServiceImpl service = new AuthenticationServiceImpl("admin123", accountServiceImpl);
        assertTrue(service.authenticateAdmin("admin123"));
    }

    @Test
    void authenticateAdmin_ShouldReturnFalse_WhenPasswordDoesNotMatch() {
        AuthenticationServiceImpl service = new AuthenticationServiceImpl("admin123", accountServiceImpl);
        assertFalse(service.authenticateAdmin("wrongpassword"));
    }
}
