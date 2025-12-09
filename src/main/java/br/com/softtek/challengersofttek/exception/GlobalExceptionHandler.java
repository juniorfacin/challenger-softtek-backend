package br.com.softtek.challengersofttek.exception;

import br.com.softtek.challengersofttek.model.ApiResponseModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 400 - Validação de campos
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseModel<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + " " + err.getDefaultMessage())
                .findFirst()
                .orElse("Erro de validação");

        log.warn("Erro de validação: {}", msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 400, "Requisição inválida: " + msg, null));
    }

    // 401 - Acesso não autorizado
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponseModel<Void>> handleUnauthorized(SecurityException ex) {
        log.error("Acesso não autorizado: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 401, "Acesso não autorizado: " + ex.getMessage(), null));
    }

    // 403 - Proibido
    @ExceptionHandler(IllegalAccessException.class)
    public ResponseEntity<ApiResponseModel<Void>> handleForbidden(IllegalAccessException ex) {
        log.error("Acesso proibido: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 403, "Acesso proibido: " + ex.getMessage(), null));
    }

    // 404 - Não encontrado
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseModel<Void>> handleNotFound(ResourceNotFoundException ex) {
        log.warn("Recurso não encontrado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 404, ex.getMessage(), null));
    }

    // 409 - Conflito
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponseModel<Void>> handleConflict(IllegalStateException ex) {
        log.error("Conflito: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 409, "Conflito: " + ex.getMessage(), null));
    }

    // 500 - Erro interno
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseModel<Void>> handleGeneral(Exception ex) {
        log.error("Erro interno no servidor: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponseModel<>(LocalDateTime.now(), 500, "Erro interno no servidor: " + ex.getMessage(), null));
    }
}
