package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.service.AnonAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth/anon")
@RequiredArgsConstructor
public class AnonAuthController {

    private final AnonAuthService service;

    @PostMapping("/start")
    public ResponseEntity<ApiResponseModel<Map<String, String>>> start() {
        var t = service.start();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 201, "Token criado",
                        Map.of("token", t.token(), "userId", t.userId())));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponseModel<Map<String, String>>> refresh(@RequestHeader("X-Anon-Token") String token) {
        var t = service.refresh(token);
        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Token atualizado",
        Map.of("token", t.token(), "userId", t.userId())));
    }

    @PostMapping("/revoke")
    public ResponseEntity<ApiResponseModel<Void>> revoke(@RequestHeader("X-Anon-Token") String token) {
        service.revoke(token);
        return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200, "Token revogado", null));
    }
}
