package br.com.softtek.challengersofttek.dto.sinalDeAlerta;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SinalDeAlertaRequestDTOTest {
    @Test
    void testGettersAndSetters() {
        SinalDeAlertaRequestDTO dto = new SinalDeAlertaRequestDTO();
        dto.setSintoma(3);
        dto.setSaudeMental(4);
        assertEquals(3, dto.getSintoma());
        assertEquals(4, dto.getSaudeMental());
    }

    @Test
    void testValidacaoCamposObrigatorios() {
        SinalDeAlertaRequestDTO dto = new SinalDeAlertaRequestDTO();
        // Testa se os campos podem ser definidos com valores válidos (1-5)
        dto.setSintoma(1);
        dto.setSaudeMental(5);
        assertEquals(1, dto.getSintoma());
        assertEquals(5, dto.getSaudeMental());
    }
}
