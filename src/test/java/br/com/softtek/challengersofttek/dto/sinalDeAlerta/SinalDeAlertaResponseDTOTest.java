package br.com.softtek.challengersofttek.dto.sinalDeAlerta;

import org.junit.jupiter.api.Test;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SinalDeAlertaResponseDTOTest {
    @Test
    void testGettersAndSetters() {
        SinalDeAlertaResponseDTO dto = new SinalDeAlertaResponseDTO();
        dto.setId("1");
        dto.setSintoma(3);
        dto.setSaudeMental(4);
        dto.setUsuarioAnonimoId("anon-xyz");
        Instant now = Instant.now();
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        assertEquals("1", dto.getId());
        assertEquals(3, dto.getSintoma());
        assertEquals(4, dto.getSaudeMental());
        assertEquals("anon-xyz", dto.getUsuarioAnonimoId());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }

    @Test
    void testConstrutorCompleto() {
        Instant now = Instant.now();
        SinalDeAlertaResponseDTO dto = new SinalDeAlertaResponseDTO(
            "1", 3, 4, "anon-xyz", now, now
        );

        assertEquals("1", dto.getId());
        assertEquals(3, dto.getSintoma());
        assertEquals(4, dto.getSaudeMental());
        assertEquals("anon-xyz", dto.getUsuarioAnonimoId());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }
}
