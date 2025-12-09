package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.model.AnonUserModel;
import br.com.softtek.challengersofttek.repository.AnonUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AnonAuthServiceTest {

    @Mock
    private AnonUserRepository repo;

    @InjectMocks
    private AnonAuthService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Corrige a injeção do hmacSecret para os testes
        try {
            var field = AnonAuthService.class.getDeclaredField("hmacSecret");
            field.setAccessible(true);
            field.set(service, "test-secret");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testStart() {
        AnonUserModel user = new AnonUserModel(null, "hash", true, LocalDateTime.now(), LocalDateTime.now(), null);
        AnonUserModel savedUser = new AnonUserModel("userId", "hash", true, LocalDateTime.now(), LocalDateTime.now(), null);
        when(repo.save(any(AnonUserModel.class))).thenReturn(savedUser);
        AnonAuthService.TokenResponse response = service.start();
        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("userId", response.userId());
    }

    @Test
    void testRefreshSuccess() {
        AnonUserModel user = new AnonUserModel("userId", "oldHash", true, LocalDateTime.now(), LocalDateTime.now(), null);
        when(repo.findByTokenHashAndActiveTrue(anyString())).thenReturn(Optional.of(user));
        when(repo.save(any(AnonUserModel.class))).thenReturn(user);
        AnonAuthService.TokenResponse response = service.refresh("oldToken");
        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("userId", response.userId());
    }

    @Test
    void testRefreshInvalidToken() {
        when(repo.findByTokenHashAndActiveTrue(anyString())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.refresh("invalid"));
    }

    @Test
    void testRevokeSuccess() {
        AnonUserModel user = new AnonUserModel("userId", "hash", true, LocalDateTime.now(), LocalDateTime.now(), null);
        when(repo.findByTokenHashAndActiveTrue(anyString())).thenReturn(Optional.of(user));
        when(repo.save(any(AnonUserModel.class))).thenReturn(user);
        assertDoesNotThrow(() -> service.revoke("token"));
        assertFalse(user.isActive());
    }

    @Test
    void testRevokeInvalidToken() {
        when(repo.findByTokenHashAndActiveTrue(anyString())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.revoke("invalid"));
    }
}
