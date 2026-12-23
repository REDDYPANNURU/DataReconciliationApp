package com.reconciliation;
import com.reconciliation.repository.*;
import com.reconciliation.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
class AuthServiceTest {
    @Test void rejectsShortPasswordWithoutSaving() {
        UserRepository users = mock(UserRepository.class);
        AuthService auth = new AuthService(users, mock(AuditRepository.class), mock(PasswordEncoder.class));
        assertThrows(IllegalArgumentException.class, () -> auth.register("asha", "short"));
        verifyNoInteractions(users);
    }
}
