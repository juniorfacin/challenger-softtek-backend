package br.com.softtek.challengersofttek.dto.cargaDeTrabalho;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CargaDeTrabalhoRequestDTOTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testValidRequestDTO() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void testAvaliacaoCarganNull() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(null);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("é obrigatório")));
    }

    @Test
    void testAvaliacaoCargaMinValue() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(0);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("deve ser no mínimo 1")));
    }

    @Test
    void testAvaliacaoCargaMaxValue() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(6);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("deve ser no máximo 5")));
    }

    @Test
    void testImpactoQualidadeVidaNull() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(null);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("é obrigatório")));
    }

    @Test
    void testImpactoQualidadeVidaMinValue() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(0);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("deve ser no mínimo 1")));
    }

    @Test
    void testImpactoQualidadeVidaMaxValue() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(6);
        dto.setHorasExtras(4);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("deve ser no máximo 5")));
    }

    @Test
    void testHorasExtrasNull() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(null);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("é obrigatório")));
    }

    @Test
    void testHorasExtrasMinValue() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(0);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("deve ser no mínimo 1")));
    }

    @Test
    void testHorasExtrasMaxValue() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(3);
        dto.setImpactoQualidadeVida(2);
        dto.setHorasExtras(6);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("deve ser no máximo 5")));
    }

    @Test
    void testAllFieldsValid() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(1);
        dto.setImpactoQualidadeVida(5);
        dto.setHorasExtras(3);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
        assertEquals(1, dto.getAvaliacaoCarga());
        assertEquals(5, dto.getImpactoQualidadeVida());
        assertEquals(3, dto.getHorasExtras());
    }

    @Test
    void testMultipleValidationErrors() {
        CargaDeTrabalhoRequestDTO dto = new CargaDeTrabalhoRequestDTO();
        dto.setAvaliacaoCarga(null);
        dto.setImpactoQualidadeVida(0);
        dto.setHorasExtras(6);

        Set<ConstraintViolation<CargaDeTrabalhoRequestDTO>> violations = validator.validate(dto);

        assertEquals(3, violations.size());
    }
}
