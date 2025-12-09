package br.com.softtek.challengersofttek.controller;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
@Tag(name = "Usuários", description = "Gerenciamento de usuários autenticados")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Cria um novo usuário com nome, email, senha e role")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Email já existe")
    })
    public ResponseEntity<ApiResponseModel<UsuarioResponseDTO>> registrar(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        log.info("Registrando novo usuário: {} - {}", dto.getNome(), dto.getEmail());

        try {
            UsuarioResponseDTO usuario = usuarioService.criarUsuario(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 201,
                            "Usuário criado com sucesso", usuario));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Email já existe")) {
                log.warn("Tentativa de registro com email duplicado: {}", dto.getEmail());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 409,
                                "Email já existe", null));
            } else {
                log.error("Erro ao registrar usuário: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 400,
                                "Erro ao criar usuário: " + e.getMessage(), null));
            }
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID", description = "Recupera um usuário específico pelo ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<ApiResponseModel<UsuarioResponseDTO>> buscarPorId(@PathVariable String id) {
        log.info("Buscando usuário por ID: {}", id);

        try {
            UsuarioResponseDTO usuario = usuarioService.buscarUsuarioPorId(id);

            return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200,
                    "Usuário encontrado", usuario));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("não encontrado")) {
                log.warn("Usuário não encontrado: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 404,
                                "Usuário não encontrado", null));
            } else {
                log.error("Erro ao buscar usuário: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 400,
                                "Erro ao buscar usuário: " + e.getMessage(), null));
            }
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário", description = "Atualiza os dados de um usuário existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "409", description = "Email já existe")
    })
    public ResponseEntity<ApiResponseModel<UsuarioResponseDTO>> atualizar(
            @PathVariable String id,
            @Valid @RequestBody UsuarioRequestDTO dto) {

        log.info("Atualizando usuário ID: {} - {}", id, dto.getEmail());

        try {
            UsuarioResponseDTO usuario = usuarioService.atualizarUsuario(id, dto);

            return ResponseEntity.ok(new ApiResponseModel<>(LocalDateTime.now(), 200,
                    "Usuário atualizado com sucesso", usuario));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("não encontrado")) {
                log.warn("Tentativa de atualizar usuário inexistente: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 404,
                                "Usuário não encontrado", null));
            } else if (e.getMessage().contains("Email já existe")) {
                log.warn("Tentativa de atualização com email duplicado: {}", dto.getEmail());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 409,
                                "Email já existe", null));
            } else {
                log.error("Erro ao atualizar usuário: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 400,
                                "Erro ao atualizar usuário: " + e.getMessage(), null));
            }
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar usuário", description = "Remove um usuário do sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuário deletado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<ApiResponseModel<Void>> deletar(@PathVariable String id) {

        log.info("Deletando usuário id: {}", id);

        try {
            usuarioService.deletarUsuario(id);

            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponseModel<>(LocalDateTime.now(), 204,
                            "Usuário deletado com sucesso", null));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("não encontrado")) {
                log.warn("Tentativa de deletar usuário inexistente: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 404,
                                "Usuário não encontrado", null));
            } else {
                log.error("Erro ao deletar usuário: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponseModel<>(LocalDateTime.now(), 400,
                                "Erro ao deletar usuário: " + e.getMessage(), null));
            }
        }
    }
}
