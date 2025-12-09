package br.com.softtek.challengersofttek.dto.comunicacao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ComunicacaoResponseDTOTest {

    private ComunicacaoResponseDTO dto;
    private Instant now;

    @BeforeEach
    void setUp() {
        now = Instant.now();
        dto = new ComunicacaoResponseDTO();
    }

    @Test
    void testConstrutorVazio_DeveInicializarObjetoVazio() {
        // Act
        ComunicacaoResponseDTO novoDTO = new ComunicacaoResponseDTO();

        // Assert
        assertNotNull(novoDTO);
        assertNull(novoDTO.getId());
        assertNull(novoDTO.getOrientacoesClaras());
        assertNull(novoDTO.getComunicacaoAberta());
        assertNull(novoDTO.getInformacoesEficientes());
        assertNull(novoDTO.getClarezaMetas());
        assertNull(novoDTO.getMedia());
        assertNull(novoDTO.getClassificacao());
        assertNull(novoDTO.getUsuarioAnonimoId());
        assertNull(novoDTO.getCreatedAt());
        assertNull(novoDTO.getUpdatedAt());
    }

    @Test
    void testConstrutorCompleto_DeveInicializarTodosOsCampos() {
        // Act
        ComunicacaoResponseDTO novoDTO = new ComunicacaoResponseDTO(
                "test-id",
                4, 3, 5, 4,
                4.0, "Ambiente Saudável",
                "user123",
                now, now
        );

        // Assert
        assertEquals("test-id", novoDTO.getId());
        assertEquals(4, novoDTO.getOrientacoesClaras());
        assertEquals(3, novoDTO.getComunicacaoAberta());
        assertEquals(5, novoDTO.getInformacoesEficientes());
        assertEquals(4, novoDTO.getClarezaMetas());
        assertEquals(4.0, novoDTO.getMedia());
        assertEquals("Ambiente Saudável", novoDTO.getClassificacao());
        assertEquals("user123", novoDTO.getUsuarioAnonimoId());
        assertEquals(now, novoDTO.getCreatedAt());
        assertEquals(now, novoDTO.getUpdatedAt());
    }

    @Test
    void testGettersESetters_DevemFuncionarCorretamente() {
        // Act & Assert
        dto.setId("test-id");
        assertEquals("test-id", dto.getId());

        dto.setOrientacoesClaras(4);
        assertEquals(4, dto.getOrientacoesClaras());

        dto.setComunicacaoAberta(3);
        assertEquals(3, dto.getComunicacaoAberta());

        dto.setInformacoesEficientes(5);
        assertEquals(5, dto.getInformacoesEficientes());

        dto.setClarezaMetas(4);
        assertEquals(4, dto.getClarezaMetas());

        dto.setMedia(4.0);
        assertEquals(4.0, dto.getMedia());

        dto.setClassificacao("Ambiente Saudável");
        assertEquals("Ambiente Saudável", dto.getClassificacao());

        dto.setUsuarioAnonimoId("user123");
        assertEquals("user123", dto.getUsuarioAnonimoId());

        dto.setCreatedAt(now);
        assertEquals(now, dto.getCreatedAt());

        dto.setUpdatedAt(now);
        assertEquals(now, dto.getUpdatedAt());
    }

    @Test
    void testEquals_ComObjetosIguais_DeveRetornarTrue() {
        // Arrange
        ComunicacaoResponseDTO dto1 = new ComunicacaoResponseDTO();
        dto1.setId("test-id");
        dto1.setOrientacoesClaras(4);
        dto1.setComunicacaoAberta(3);
        dto1.setInformacoesEficientes(5);
        dto1.setClarezaMetas(4);
        dto1.setMedia(4.0);
        dto1.setClassificacao("Ambiente Saudável");
        dto1.setUsuarioAnonimoId("user123");
        dto1.setCreatedAt(now);
        dto1.setUpdatedAt(now);

        ComunicacaoResponseDTO dto2 = new ComunicacaoResponseDTO();
        dto2.setId("test-id");
        dto2.setOrientacoesClaras(4);
        dto2.setComunicacaoAberta(3);
        dto2.setInformacoesEficientes(5);
        dto2.setClarezaMetas(4);
        dto2.setMedia(4.0);
        dto2.setClassificacao("Ambiente Saudável");
        dto2.setUsuarioAnonimoId("user123");
        dto2.setCreatedAt(now);
        dto2.setUpdatedAt(now);

        // Act & Assert
        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testEquals_ComObjetosDiferentes_DeveRetornarFalse() {
        // Arrange
        ComunicacaoResponseDTO dto1 = new ComunicacaoResponseDTO();
        dto1.setId("test-id-1");
        dto1.setOrientacoesClaras(4);
        dto1.setMedia(4.0);

        ComunicacaoResponseDTO dto2 = new ComunicacaoResponseDTO();
        dto2.setId("test-id-2");
        dto2.setOrientacoesClaras(5);
        dto2.setMedia(4.5);

        // Act & Assert
        assertNotEquals(dto1, dto2);
    }

    @Test
    void testEquals_ComObjetoNulo_DeveRetornarFalse() {
        // Arrange
        dto.setId("test-id");

        // Act & Assert
        assertNotEquals(dto, null);
    }

    @Test
    void testEquals_ComClasseDiferente_DeveRetornarFalse() {
        // Arrange
        dto.setId("test-id");

        // Act & Assert
        assertNotEquals(dto, "string-object");
    }

    @Test
    void testHashCode_ComObjetosIguais_DeveRetornarMesmoHash() {
        // Arrange
        ComunicacaoResponseDTO dto1 = new ComunicacaoResponseDTO();
        dto1.setId("test-id");
        dto1.setOrientacoesClaras(4);

        ComunicacaoResponseDTO dto2 = new ComunicacaoResponseDTO();
        dto2.setId("test-id");
        dto2.setOrientacoesClaras(4);

        // Act & Assert
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString_DeveConterTodosOsCampos() {
        // Arrange
        dto.setId("test-id");
        dto.setOrientacoesClaras(4);
        dto.setComunicacaoAberta(3);
        dto.setInformacoesEficientes(5);
        dto.setClarezaMetas(4);
        dto.setMedia(4.0);
        dto.setClassificacao("Ambiente Saudável");
        dto.setUsuarioAnonimoId("user123");
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        // Act
        String toString = dto.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("id"));
        assertTrue(toString.contains("orientacoesClaras"));
        assertTrue(toString.contains("comunicacaoAberta"));
        assertTrue(toString.contains("informacoesEficientes"));
        assertTrue(toString.contains("clarezaMetas"));
        assertTrue(toString.contains("media"));
        assertTrue(toString.contains("classificacao"));
        assertTrue(toString.contains("usuarioAnonimoId"));
    }

    @Test
    void testCamposNumericos_DevemAceitarValoresValidos() {
        // Act & Assert
        dto.setOrientacoesClaras(1);
        assertEquals(1, dto.getOrientacoesClaras());

        dto.setOrientacoesClaras(5);
        assertEquals(5, dto.getOrientacoesClaras());

        dto.setMedia(0.0);
        assertEquals(0.0, dto.getMedia());

        dto.setMedia(5.0);
        assertEquals(5.0, dto.getMedia());
    }

    @Test
    void testClassificacao_DeveAceitarValoresEsperados() {
        // Act & Assert
        dto.setClassificacao("Atenção");
        assertEquals("Atenção", dto.getClassificacao());

        dto.setClassificacao("Zona de Alerta");
        assertEquals("Zona de Alerta", dto.getClassificacao());

        dto.setClassificacao("Ambiente Saudável");
        assertEquals("Ambiente Saudável", dto.getClassificacao());
    }

    @Test
    void testInstants_DevemSerConsistentes() {
        // Arrange
        Instant created = Instant.now();
        Instant updated = created.plusSeconds(60);

        // Act
        dto.setCreatedAt(created);
        dto.setUpdatedAt(updated);

        // Assert
        assertEquals(created, dto.getCreatedAt());
        assertEquals(updated, dto.getUpdatedAt());
        assertTrue(dto.getUpdatedAt().isAfter(dto.getCreatedAt()));
    }
}
