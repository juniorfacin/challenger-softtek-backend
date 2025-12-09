package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.login.LoginRequestDTO;
import br.com.softtek.challengersofttek.dto.login.LoginResponseDTO;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioRequestDTO;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioResponseDTO;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Autenticação", description = "Endpoints para autenticação de usuários")
public class LoginController {

    private final UsuarioService usuarioService;

    @PostMapping("/login")
    @Operation(summary = "Login de usuário", description = "Autentica usuário e retorna token JWT para acesso às métricas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Credenciais inválidas"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos")
    })
    public ResponseEntity<ApiResponseModel<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO loginRequest) {

        log.info("Tentativa de login para usuário: {}", loginRequest.getEmail());

        try {
            UsuarioResponseDTO usuario = usuarioService.autenticar(
                    loginRequest.getEmail(),
                    loginRequest.getSenha()
            );

            LoginResponseDTO loginResponse = LoginResponseDTO.builder()
                    .id(usuario.getId())
                    .email(usuario.getEmail())
                    .role(usuario.getRole())
                    .token(usuario.getToken())
                    .tokenType("Bearer")
                    .expiresIn(86400L) // 24 horas
                    .build();

            log.info("Login realizado com sucesso para usuário: {}", loginRequest.getEmail());

            return ResponseEntity.ok(
                    new ApiResponseModel<>(
                            LocalDateTime.now(),
                            200,
                            "Login realizado com sucesso",
                            loginResponse
                    )
            );

        } catch (RuntimeException e) {
            log.warn("Falha no login para usuário: {} - Erro: {}", loginRequest.getEmail(), e.getMessage());

            return ResponseEntity.status(401)
                    .body(new ApiResponseModel<>(
                            LocalDateTime.now(),
                            401,
                            "Credenciais inválidas",
                            null
                    ));
        }
    }

    @PostMapping("/validate")
    @Operation(summary = "Validar token", description = "Valida se o token JWT ainda é válido")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token válido"),
            @ApiResponse(responseCode = "401", description = "Token inválido ou expirado")
    })
    public ResponseEntity<ApiResponseModel<String>> validateToken(
            @RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401)
                    .body(new ApiResponseModel<>(
                            LocalDateTime.now(),
                            401,
                            "Token não fornecido ou formato inválido",
                            null
                    ));
        }

        String token = authHeader.substring(7);

        try {
            boolean isValid = usuarioService.validarToken(token);

            if (isValid) {
                return ResponseEntity.ok(
                        new ApiResponseModel<>(
                                LocalDateTime.now(),
                                200,
                                "Token válido",
                                "Token está ativo e pode ser usado"
                        )
                );
            } else {
                return ResponseEntity.status(401)
                        .body(new ApiResponseModel<>(
                                LocalDateTime.now(),
                                401,
                                "Token inválido ou expirado",
                                null
                        ));
            }

        } catch (Exception e) {
            log.warn("Erro ao validar token: {}", e.getMessage());

            return ResponseEntity.status(401)
                    .body(new ApiResponseModel<>(
                            LocalDateTime.now(),
                            401,
                            "Token inválido",
                            null
                    ));
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Cria um novo usuário e retorna token JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Email já existe")
    })
    public ResponseEntity<ApiResponseModel<LoginResponseDTO>> registrar(
            @Valid @RequestBody UsuarioRequestDTO usuarioRequest) {

        log.info("Registrando novo usuário: {}", usuarioRequest.getEmail());

        try {
            UsuarioResponseDTO usuario = usuarioService.criarUsuario(usuarioRequest);

            LoginResponseDTO loginResponse = LoginResponseDTO.builder()
                    .id(usuario.getId())
                    .email(usuario.getEmail())
                    .nome(usuario.getNome())
                    .role(usuario.getRole())
                    .token(usuario.getToken())
                    .tokenType("Bearer")
                    .expiresIn(86400L) // 24 horas
                    .build();

            log.info("Usuário registrado com sucesso: {}", usuarioRequest.getEmail());

            return ResponseEntity.status(201)
                    .body(new ApiResponseModel<>(
                            LocalDateTime.now(),
                            201,
                            "Usuário criado com sucesso",
                            loginResponse
                    ));

        } catch (RuntimeException e) {
            if (e.getMessage().contains("Email já existe")) {
                log.warn("Tentativa de registro com email duplicado: {}", usuarioRequest.getEmail());

                return ResponseEntity.status(409)
                        .body(new ApiResponseModel<>(
                                LocalDateTime.now(),
                                409,
                                "Email já existe",
                                null
                        ));
            } else {
                log.error("Erro ao registrar usuário: {}", e.getMessage());

                return ResponseEntity.status(400)
                        .body(new ApiResponseModel<>(
                                LocalDateTime.now(),
                                400,
                                "Erro ao criar usuário: " + e.getMessage(),
                                null
                        ));
            }
        }
    }
}
