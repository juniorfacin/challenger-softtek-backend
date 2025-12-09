package br.com.softtek.challengersofttek.dto.mapeamentoRisco;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapeamentoRiscoRequestDTOTest {
    @Test
    void testGettersAndSetters() {
        MapeamentoRiscoRequestDTO dto = new MapeamentoRiscoRequestDTO();
        dto.setEmojiDoDia(2);
        dto.setSentimentoHoje(3);
        assertEquals(2, dto.getEmojiDoDia());
        assertEquals(3, dto.getSentimentoHoje());
    }
}
