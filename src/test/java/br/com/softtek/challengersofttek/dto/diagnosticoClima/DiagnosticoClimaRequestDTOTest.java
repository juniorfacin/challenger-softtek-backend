package br.com.softtek.challengersofttek.dto.diagnosticoClima;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DiagnosticoClimaRequestDTOTest {

    private Validator validator;
    private DiagnosticoClimaRequestDTO dto;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();

        dto = new DiagnosticoClimaRequestDTO();
        dto.setRelacionamentoChefe(4);
        dto.setRelacionamentoColegas(5);
        dto.setTratadoComRespeito(4);
        dto.setRelacionamentoSaudavel(5);
        dto.setLiberdadeExpressao(3);
        dto.setSentirseAcolhido(4);
        dto.setEspiritCooperacao(5);
    }

    @Test
    void testValidacao_ComDadosValidos() {
        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertTrue(violations.isEmpty(), "Não deveria haver violações de validação");
    }

    @Test
    void testValidacao_ComRelacionamentoChefenull() {
        // Arrange
        dto.setRelacionamentoChefe(null);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("É obrigatório informar 'relacionamentoChefe'")));
    }

    @Test
    void testValidacao_ComRelacionamentoChefeMenorQueUm() {
        // Arrange
        dto.setRelacionamentoChefe(0);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("'relacionamentoChefe' deve ser no mínimo 1")));
    }

    @Test
    void testValidacao_ComRelacionamentoChefeMaiorQueCinco() {
        // Arrange
        dto.setRelacionamentoChefe(6);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("'relacionamentoChefe' deve ser no máximo 5")));
    }

    @Test
    void testValidacao_ComRelacionamentoColegasNull() {
        // Arrange
        dto.setRelacionamentoColegas(null);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("É obrigatório informar 'relacionamentoColegas'")));
    }

    @Test
    void testValidacao_ComTratadoComRespeitoInvalido() {
        // Arrange
        dto.setTratadoComRespeito(-1);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("'tratadoComRespeito' deve ser no mínimo 1")));
    }

    @Test
    void testValidacao_ComRelacionamentoSaudavelInvalido() {
        // Arrange
        dto.setRelacionamentoSaudavel(10);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("'relacionamentoSaudavel' deve ser no máximo 5")));
    }

    @Test
    void testValidacao_ComLiberdadeExpressaoNull() {
        // Arrange
        dto.setLiberdadeExpressao(null);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("É obrigatório informar 'liberdadeExpressao'")));
    }

    @Test
    void testValidacao_ComSentirseAcolhidoInvalido() {
        // Arrange
        dto.setSentirseAcolhido(0);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("'sentirseAcolhido' deve ser no mínimo 1")));
    }

    @Test
    void testValidacao_ComEspiritCooperacaoInvalido() {
        // Arrange
        dto.setEspiritCooperacao(7);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().contains("'espiritCooperacao' deve ser no máximo 5")));
    }

    @Test
    void testValidacao_ComMultiplosErros() {
        // Arrange
        DiagnosticoClimaRequestDTO dtoInvalido = new DiagnosticoClimaRequestDTO();
        dtoInvalido.setRelacionamentoChefe(null);
        dtoInvalido.setRelacionamentoColegas(0);
        dtoInvalido.setTratadoComRespeito(6);
        dtoInvalido.setRelacionamentoSaudavel(null);
        dtoInvalido.setLiberdadeExpressao(-1);
        dtoInvalido.setSentirseAcolhido(null);
        dtoInvalido.setEspiritCooperacao(10);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dtoInvalido);

        // Assert
        assertFalse(violations.isEmpty());
        assertEquals(7, violations.size()); // 7 campos com erro
    }

    @Test
    void testValidacao_ComValoresLimiteValidos() {
        // Arrange - Testando valores nas bordas válidas
        dto.setRelacionamentoChefe(1);
        dto.setRelacionamentoColegas(1);
        dto.setTratadoComRespeito(1);
        dto.setRelacionamentoSaudavel(1);
        dto.setLiberdadeExpressao(1);
        dto.setSentirseAcolhido(1);
        dto.setEspiritCooperacao(1);

        // Act
        Set<ConstraintViolation<DiagnosticoClimaRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertTrue(violations.isEmpty(), "Valores 1 devem ser válidos");

        // Arrange - Testando com valores máximos
        dto.setRelacionamentoChefe(5);
        dto.setRelacionamentoColegas(5);
        dto.setTratadoComRespeito(5);
        dto.setRelacionamentoSaudavel(5);
        dto.setLiberdadeExpressao(5);
        dto.setSentirseAcolhido(5);
        dto.setEspiritCooperacao(5);

        // Act
        violations = validator.validate(dto);

        // Assert
        assertTrue(violations.isEmpty(), "Valores 5 devem ser válidos");
    }

    @Test
    void testGettersESetters() {
        // Arrange
        DiagnosticoClimaRequestDTO novoDto = new DiagnosticoClimaRequestDTO();

        // Act
        novoDto.setRelacionamentoChefe(3);
        novoDto.setRelacionamentoColegas(4);
        novoDto.setTratadoComRespeito(2);
        novoDto.setRelacionamentoSaudavel(5);
        novoDto.setLiberdadeExpressao(1);
        novoDto.setSentirseAcolhido(3);
        novoDto.setEspiritCooperacao(4);

        // Assert
        assertEquals(3, novoDto.getRelacionamentoChefe());
        assertEquals(4, novoDto.getRelacionamentoColegas());
        assertEquals(2, novoDto.getTratadoComRespeito());
        assertEquals(5, novoDto.getRelacionamentoSaudavel());
        assertEquals(1, novoDto.getLiberdadeExpressao());
        assertEquals(3, novoDto.getSentirseAcolhido());
        assertEquals(4, novoDto.getEspiritCooperacao());
    }
}
