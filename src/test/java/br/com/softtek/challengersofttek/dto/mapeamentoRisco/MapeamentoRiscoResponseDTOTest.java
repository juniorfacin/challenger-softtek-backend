package br.com.softtek.challengersofttek.dto.mapeamentoRisco;

import org.junit.jupiter.api.Test;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class MapeamentoRiscoResponseDTOTest {
    @Test
    void testGettersAndSetters() {
        MapeamentoRiscoResponseDTO dto = new MapeamentoRiscoResponseDTO();
        dto.setId("1");
        dto.setEmojiDoDia(2);
        dto.setSentimentoHoje(3);
        dto.setUsuarioAnonimoId("anon-xyz");
        Instant now = Instant.now();
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);
        assertEquals("1", dto.getId());
        assertEquals(2, dto.getEmojiDoDia());
        assertEquals(3, dto.getSentimentoHoje());
        assertEquals("anon-xyz", dto.getUsuarioAnonimoId());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }
}

