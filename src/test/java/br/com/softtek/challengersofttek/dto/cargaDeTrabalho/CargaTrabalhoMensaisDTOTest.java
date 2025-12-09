package br.com.softtek.challengersofttek.dto.cargaDeTrabalho;

import br.com.softtek.challengersofttek.dto.metrics.CargaTrabalhoMensaisDTO;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class CargaTrabalhoMensaisDTOTest {
    @Test
    void testCargaTrabalhoMensaisDTO_CreationAndGetters() {
        Instant inicio = Instant.parse("2024-09-01T00:00:00Z");
        Instant fim = Instant.parse("2024-09-30T23:59:59Z");
        int ano = 2024;
        int mes = 9;

        CargaTrabalhoMensaisDTO.WorkloadMetrics workload = new CargaTrabalhoMensaisDTO.WorkloadMetrics(3.5, "Média", "Média");
        CargaTrabalhoMensaisDTO.FreqMetrics afetaQualidade = new CargaTrabalhoMensaisDTO.FreqMetrics(2.8, "Leve", "Às vezes");
        CargaTrabalhoMensaisDTO.FreqMetrics foraHorario = new CargaTrabalhoMensaisDTO.FreqMetrics(1.2, "Muito Leve", "Raramente");

        CargaTrabalhoMensaisDTO dto = new CargaTrabalhoMensaisDTO(
                inicio, fim, ano, mes, workload, afetaQualidade, foraHorario
        );

        assertEquals(inicio, dto.inicioPeriodo());
        assertEquals(fim, dto.fimPeriodo());
        assertEquals(ano, dto.ano());
        assertEquals(mes, dto.mes());
        assertEquals(workload, dto.avaliacaoCarga());
        assertEquals(afetaQualidade, dto.afetaQualidade());
        assertEquals(foraHorario, dto.foraHorario());

        // Testando os records internos com a nova estrutura incluindo o campo resultado
        assertEquals(3.5, workload.mediaMensal());
        assertEquals("Média", workload.nivel());
        assertEquals("Média", workload.resultado());

        assertEquals(2.8, afetaQualidade.mediaMensal());
        assertEquals("Leve", afetaQualidade.nivel());
        assertEquals("Às vezes", afetaQualidade.resultado());

        assertEquals(1.2, foraHorario.mediaMensal());
        assertEquals("Muito Leve", foraHorario.nivel());
        assertEquals("Raramente", foraHorario.resultado());
    }
}
