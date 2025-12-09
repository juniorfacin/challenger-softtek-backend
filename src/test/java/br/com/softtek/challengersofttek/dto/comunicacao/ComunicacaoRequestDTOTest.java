package br.com.softtek.challengersofttek.dto.comunicacao;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ComunicacaoRequestDTOTest {

    private Validator validator;
    private ComunicacaoRequestDTO dto;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        dto = new ComunicacaoRequestDTO();
    }

    @Test
    void testValidacao_ComTodosOsCamposValidos_DevePassar() {
        // Arrange
        dto.setOrientacoesClaras(4);
        dto.setComunicacaoAberta(3);
        dto.setInformacoesEficientes(5);
        dto.setClarezaMetas(4);

        // Act
        Set<ConstraintViolation<ComunicacaoRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidacao_ComCamposNulos_DeveFalhar() {
        // Arrange - todos os campos são null por padrão

        // Act
        Set<ConstraintViolation<ComunicacaoRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertEquals(4, violations.size());

        boolean foundOrientacoesClaras = violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("orientacoesClaras"));
        boolean foundComunicacaoAberta = violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("comunicacaoAberta"));
        boolean foundInformacoesEficientes = violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("informacoesEficientes"));
        boolean foundClarezaMetas = violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("clarezaMetas"));

        assertTrue(foundOrientacoesClaras);
        assertTrue(foundComunicacaoAberta);
        assertTrue(foundInformacoesEficientes);
        assertTrue(foundClarezaMetas);
    }

    @Test
    void testValidacao_ComValoresAbaixoDoMinimo_DeveFalhar() {
        // Arrange
        dto.setOrientacoesClaras(0);
        dto.setComunicacaoAberta(0);
        dto.setInformacoesEficientes(0);
        dto.setClarezaMetas(0);

        // Act
        Set<ConstraintViolation<ComunicacaoRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertEquals(4, violations.size());
        violations.forEach(v ->
            assertTrue(v.getMessage().contains("deve ser no mínimo 1")));
    }

    @Test
    void testValidacao_ComValoresAcimaDoMaximo_DeveFalhar() {
        // Arrange
        dto.setOrientacoesClaras(6);
        dto.setComunicacaoAberta(6);
        dto.setInformacoesEficientes(6);
        dto.setClarezaMetas(6);

        // Act
        Set<ConstraintViolation<ComunicacaoRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertEquals(4, violations.size());
        violations.forEach(v ->
            assertTrue(v.getMessage().contains("deve ser no máximo 5")));
    }

    @Test
    void testValidacao_ComValoresLimiteInferior_DevePassar() {
        // Arrange
        dto.setOrientacoesClaras(1);
        dto.setComunicacaoAberta(1);
        dto.setInformacoesEficientes(1);
        dto.setClarezaMetas(1);

        // Act
        Set<ConstraintViolation<ComunicacaoRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testValidacao_ComValoresLimiteSuperior_DevePassar() {
        // Arrange
        dto.setOrientacoesClaras(5);
        dto.setComunicacaoAberta(5);
        dto.setInformacoesEficientes(5);
        dto.setClarezaMetas(5);

        // Act
        Set<ConstraintViolation<ComunicacaoRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testGettersESetters_DevemFuncionarCorretamente() {
        // Act & Assert
        dto.setOrientacoesClaras(4);
        assertEquals(4, dto.getOrientacoesClaras());

        dto.setComunicacaoAberta(3);
        assertEquals(3, dto.getComunicacaoAberta());

        dto.setInformacoesEficientes(5);
        assertEquals(5, dto.getInformacoesEficientes());

        dto.setClarezaMetas(2);
        assertEquals(2, dto.getClarezaMetas());
    }

    @Test
    void testEquals_ComObjetosIguais_DeveRetornarTrue() {
        // Arrange
        ComunicacaoRequestDTO dto1 = new ComunicacaoRequestDTO();
        dto1.setOrientacoesClaras(4);
        dto1.setComunicacaoAberta(3);
        dto1.setInformacoesEficientes(5);
        dto1.setClarezaMetas(4);

        ComunicacaoRequestDTO dto2 = new ComunicacaoRequestDTO();
        dto2.setOrientacoesClaras(4);
        dto2.setComunicacaoAberta(3);
        dto2.setInformacoesEficientes(5);
        dto2.setClarezaMetas(4);

        // Act & Assert
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testEquals_ComObjetosDiferentes_DeveRetornarFalse() {
        // Arrange
        ComunicacaoRequestDTO dto1 = new ComunicacaoRequestDTO();
        dto1.setOrientacoesClaras(4);
        dto1.setComunicacaoAberta(3);
        dto1.setInformacoesEficientes(5);
        dto1.setClarezaMetas(4);

        ComunicacaoRequestDTO dto2 = new ComunicacaoRequestDTO();
        dto2.setOrientacoesClaras(5);
        dto2.setComunicacaoAberta(4);
        dto2.setInformacoesEficientes(3);
        dto2.setClarezaMetas(5);

        // Act & Assert
        assertNotEquals(dto1, dto2);
    }

    @Test
    void testToString_DeveConterTodosOsCampos() {
        // Arrange
        dto.setOrientacoesClaras(4);
        dto.setComunicacaoAberta(3);
        dto.setInformacoesEficientes(5);
        dto.setClarezaMetas(4);

        // Act
        String toString = dto.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("orientacoesClaras"));
        assertTrue(toString.contains("comunicacaoAberta"));
        assertTrue(toString.contains("informacoesEficientes"));
        assertTrue(toString.contains("clarezaMetas"));
    }
}
