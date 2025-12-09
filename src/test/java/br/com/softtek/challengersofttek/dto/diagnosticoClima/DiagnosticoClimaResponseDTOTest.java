package br.com.softtek.challengersofttek.dto.diagnosticoClima;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class DiagnosticoClimaResponseDTOTest {

    private DiagnosticoClimaResponseDTO dto;

    @BeforeEach
    void setUp() {
        dto = new DiagnosticoClimaResponseDTO();
    }

    @Test
    void testConstrutorVazio() {
        // Act
        DiagnosticoClimaResponseDTO response = new DiagnosticoClimaResponseDTO();

        // Assert
        assertNotNull(response);
        assertNull(response.getId());
        assertNull(response.getRelacionamentoChefe());
        assertNull(response.getRelacionamentoColegas());
        assertNull(response.getTratadoComRespeito());
        assertNull(response.getRelacionamentoSaudavel());
        assertNull(response.getLiberdadeExpressao());
        assertNull(response.getSentirseAcolhido());
        assertNull(response.getEspiritCooperacao());
        assertNull(response.getMedia());
        assertNull(response.getClassificacao());
        assertNull(response.getUsuarioAnonimoId());
        assertNull(response.getCreatedAt());
        assertNull(response.getUpdatedAt());
    }

    @Test
    void testConstrutorComTodosParametros() {
        // Arrange
        String id = "test-id";
        Integer relacionamentoChefe = 4;
        Integer relacionamentoColegas = 5;
        Integer tratadoComRespeito = 4;
        Integer relacionamentoSaudavel = 5;
        Integer liberdadeExpressao = 3;
        Integer sentirseAcolhido = 4;
        Integer espiritCooperacao = 5;
        Double media = 4.3;
        String classificacao = "Bom";
        String usuarioAnonimoId = "user-123";
        Instant createdAt = Instant.now();
        Instant updatedAt = Instant.now();

        // Act
        DiagnosticoClimaResponseDTO response = new DiagnosticoClimaResponseDTO(
                id, relacionamentoChefe, relacionamentoColegas, tratadoComRespeito,
                relacionamentoSaudavel, liberdadeExpressao, sentirseAcolhido,
                espiritCooperacao, media, classificacao, usuarioAnonimoId,
                createdAt, updatedAt
        );

        // Assert
        assertEquals(id, response.getId());
        assertEquals(relacionamentoChefe, response.getRelacionamentoChefe());
        assertEquals(relacionamentoColegas, response.getRelacionamentoColegas());
        assertEquals(tratadoComRespeito, response.getTratadoComRespeito());
        assertEquals(relacionamentoSaudavel, response.getRelacionamentoSaudavel());
        assertEquals(liberdadeExpressao, response.getLiberdadeExpressao());
        assertEquals(sentirseAcolhido, response.getSentirseAcolhido());
        assertEquals(espiritCooperacao, response.getEspiritCooperacao());
        assertEquals(media, response.getMedia());
        assertEquals(classificacao, response.getClassificacao());
        assertEquals(usuarioAnonimoId, response.getUsuarioAnonimoId());
        assertEquals(createdAt, response.getCreatedAt());
        assertEquals(updatedAt, response.getUpdatedAt());
    }

    @Test
    void testSettersEGetters() {
        // Arrange
        String id = "test-id-123";
        Integer relacionamentoChefe = 3;
        Integer relacionamentoColegas = 4;
        Integer tratadoComRespeito = 5;
        Integer relacionamentoSaudavel = 2;
        Integer liberdadeExpressao = 4;
        Integer sentirseAcolhido = 3;
        Integer espiritCooperacao = 5;
        Double media = 3.7;
        String classificacao = "Regular";
        String usuarioAnonimoId = "anonymous-456";
        Instant createdAt = Instant.parse("2024-01-15T10:30:00Z");
        Instant updatedAt = Instant.parse("2024-01-15T11:30:00Z");

        // Act
        dto.setId(id);
        dto.setRelacionamentoChefe(relacionamentoChefe);
        dto.setRelacionamentoColegas(relacionamentoColegas);
        dto.setTratadoComRespeito(tratadoComRespeito);
        dto.setRelacionamentoSaudavel(relacionamentoSaudavel);
        dto.setLiberdadeExpressao(liberdadeExpressao);
        dto.setSentirseAcolhido(sentirseAcolhido);
        dto.setEspiritCooperacao(espiritCooperacao);
        dto.setMedia(media);
        dto.setClassificacao(classificacao);
        dto.setUsuarioAnonimoId(usuarioAnonimoId);
        dto.setCreatedAt(createdAt);
        dto.setUpdatedAt(updatedAt);

        // Assert
        assertEquals(id, dto.getId());
        assertEquals(relacionamentoChefe, dto.getRelacionamentoChefe());
        assertEquals(relacionamentoColegas, dto.getRelacionamentoColegas());
        assertEquals(tratadoComRespeito, dto.getTratadoComRespeito());
        assertEquals(relacionamentoSaudavel, dto.getRelacionamentoSaudavel());
        assertEquals(liberdadeExpressao, dto.getLiberdadeExpressao());
        assertEquals(sentirseAcolhido, dto.getSentirseAcolhido());
        assertEquals(espiritCooperacao, dto.getEspiritCooperacao());
        assertEquals(media, dto.getMedia());
        assertEquals(classificacao, dto.getClassificacao());
        assertEquals(usuarioAnonimoId, dto.getUsuarioAnonimoId());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    void testEqualsEHashCode() {
        // Arrange
        DiagnosticoClimaResponseDTO dto1 = new DiagnosticoClimaResponseDTO();
        dto1.setId("test-id");
        dto1.setRelacionamentoChefe(4);
        dto1.setRelacionamentoColegas(5);
        dto1.setMedia(4.5);
        dto1.setClassificacao("Bom");

        DiagnosticoClimaResponseDTO dto2 = new DiagnosticoClimaResponseDTO();
        dto2.setId("test-id");
        dto2.setRelacionamentoChefe(4);
        dto2.setRelacionamentoColegas(5);
        dto2.setMedia(4.5);
        dto2.setClassificacao("Bom");

        DiagnosticoClimaResponseDTO dto3 = new DiagnosticoClimaResponseDTO();
        dto3.setId("different-id");
        dto3.setRelacionamentoChefe(3);

        // Assert
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testToString() {
        // Arrange
        dto.setId("test-123");
        dto.setRelacionamentoChefe(4);
        dto.setMedia(4.2);
        dto.setClassificacao("Bom");

        // Act
        String toString = dto.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("DiagnosticoClimaResponseDTO"));
        assertTrue(toString.contains("test-123"));
        assertTrue(toString.contains("4"));
        assertTrue(toString.contains("4.2"));
        assertTrue(toString.contains("Bom"));
    }

    @Test
    void testComValoresLimite() {
        // Arrange & Act
        dto.setRelacionamentoChefe(1);
        dto.setRelacionamentoColegas(5);
        dto.setTratadoComRespeito(1);
        dto.setRelacionamentoSaudavel(5);
        dto.setLiberdadeExpressao(1);
        dto.setSentirseAcolhido(5);
        dto.setEspiritCooperacao(1);
        dto.setMedia(1.0);

        // Assert
        assertEquals(1, dto.getRelacionamentoChefe());
        assertEquals(5, dto.getRelacionamentoColegas());
        assertEquals(1, dto.getTratadoComRespeito());
        assertEquals(5, dto.getRelacionamentoSaudavel());
        assertEquals(1, dto.getLiberdadeExpressao());
        assertEquals(5, dto.getSentirseAcolhido());
        assertEquals(1, dto.getEspiritCooperacao());
        assertEquals(1.0, dto.getMedia());
    }

    @Test
    void testComValoresNulos() {
        // Act
        dto.setId(null);
        dto.setRelacionamentoChefe(null);
        dto.setRelacionamentoColegas(null);
        dto.setTratadoComRespeito(null);
        dto.setRelacionamentoSaudavel(null);
        dto.setLiberdadeExpressao(null);
        dto.setSentirseAcolhido(null);
        dto.setEspiritCooperacao(null);
        dto.setMedia(null);
        dto.setClassificacao(null);
        dto.setUsuarioAnonimoId(null);
        dto.setCreatedAt(null);
        dto.setUpdatedAt(null);

        // Assert
        assertNull(dto.getId());
        assertNull(dto.getRelacionamentoChefe());
        assertNull(dto.getRelacionamentoColegas());
        assertNull(dto.getTratadoComRespeito());
        assertNull(dto.getRelacionamentoSaudavel());
        assertNull(dto.getLiberdadeExpressao());
        assertNull(dto.getSentirseAcolhido());
        assertNull(dto.getEspiritCooperacao());
        assertNull(dto.getMedia());
        assertNull(dto.getClassificacao());
        assertNull(dto.getUsuarioAnonimoId());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }

    @Test
    void testComDatasEspecificas() {
        // Arrange
        Instant dataEspecifica1 = Instant.parse("2024-12-25T10:15:30Z");
        Instant dataEspecifica2 = Instant.parse("2024-12-25T15:45:20Z");

        // Act
        dto.setCreatedAt(dataEspecifica1);
        dto.setUpdatedAt(dataEspecifica2);

        // Assert
        assertEquals(dataEspecifica1, dto.getCreatedAt());
        assertEquals(dataEspecifica2, dto.getUpdatedAt());
        assertTrue(dto.getUpdatedAt().isAfter(dto.getCreatedAt()));
    }

    @Test
    void testComClassificacoesDiferentes() {
        // Test para diferentes tipos de classificação
        String[] classificacoes = {"Excelente", "Bom", "Regular", "Ruim", "Péssimo"};

        for (String classificacao : classificacoes) {
            // Act
            dto.setClassificacao(classificacao);

            // Assert
            assertEquals(classificacao, dto.getClassificacao());
        }
    }

    @Test
    void testComMediasVariadas() {
        // Test para diferentes valores de média
        Double[] medias = {1.0, 2.5, 3.7, 4.2, 5.0};

        for (Double media : medias) {
            // Act
            dto.setMedia(media);

            // Assert
            assertEquals(media, dto.getMedia());
        }
    }
}
