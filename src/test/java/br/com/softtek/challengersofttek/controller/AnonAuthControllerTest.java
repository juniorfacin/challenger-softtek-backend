package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.service.AnonAuthService;
import br.com.softtek.challengersofttek.service.AnonAuthService.TokenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnonAuthControllerTest {

    @Mock
    private AnonAuthService service;

    @InjectMocks
    private AnonAuthController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testStart() {
        TokenResponse tokenObj = new TokenResponse("token123", "user456");
        when(service.start()).thenReturn(tokenObj);
        ResponseEntity<ApiResponseModel<Map<String, String>>> response = controller.start();
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Token criado", response.getBody().getMessage());
        assertEquals("token123", response.getBody().getData().get("token"));
        assertEquals("user456", response.getBody().getData().get("userId"));
    }

    @Test
    void testRefresh() {
        TokenResponse tokenObj = new TokenResponse("token789", "user999");
        when(service.refresh("tok")).thenReturn(tokenObj);
        ResponseEntity<ApiResponseModel<Map<String, String>>> response = controller.refresh("tok");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Token atualizado", response.getBody().getMessage());
        assertEquals("token789", response.getBody().getData().get("token"));
        assertEquals("user999", response.getBody().getData().get("userId"));
    }

    @Test
    void testRevoke() {
        doNothing().when(service).revoke("tok");
        ResponseEntity<ApiResponseModel<Void>> response = controller.revoke("tok");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Token revogado", response.getBody().getMessage());
        assertNull(response.getBody().getData());
    }
}
