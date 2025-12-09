package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoRequestDTO;
import br.com.softtek.challengersofttek.dto.metrics.CargaTrabalhoMensaisDTO;
import br.com.softtek.challengersofttek.mapper.CargaDeTrabalhoMapper;
import br.com.softtek.challengersofttek.model.ApiResponseModel;
import br.com.softtek.challengersofttek.model.CargaDeTrabalhoModel;
import br.com.softtek.challengersofttek.model.PageResponse;
import br.com.softtek.challengersofttek.service.CargaDeTrabalhoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CargaDeTrabalhoControllerTest {

    @Mock
    private CargaDeTrabalhoService service;

    @InjectMocks
    private CargaDeTrabalhoController controller;

    @Test
    void testCriar() {
        CargaDeTrabalhoRequestDTO req = new CargaDeTrabalhoRequestDTO();
        req.setAvaliacaoCarga(4);
        req.setImpactoQualidadeVida(3);
        req.setHorasExtras(2);
        CargaDeTrabalhoModel salvo = new CargaDeTrabalhoModel("456", 4, 3, 2, "anonId", Instant.now(), Instant.now());
        when(service.salvar(any())).thenReturn(salvo);

        ResponseEntity<ApiResponseModel<br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO>> response = controller.criar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(201, response.getBody().getStatus());
        assertEquals("Fator criado com sucesso", response.getBody().getMessage());
        assertEquals("456", response.getBody().getData().getId());
    }

    @Test
    void testListar() {
        CargaDeTrabalhoModel m = new CargaDeTrabalhoModel("1", 4, 3, 2, "anonId", Instant.now(), Instant.now());
        when(service.listar(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(m), PageRequest.of(0, 10), 1));

        ResponseEntity<ApiResponseModel<PageResponse<br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO>>> response = controller.listar(0, 10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getStatus());
        assertEquals("Lista de fatores recuperada", response.getBody().getMessage());
        assertEquals(1, response.getBody().getData().getContent().size());
        assertEquals("1", response.getBody().getData().getContent().get(0).getId());
    }

    @Test
    void testListarPorUsuario() {
        CargaDeTrabalhoModel m = new CargaDeTrabalhoModel("1", 4, 3, 2, "anonId", Instant.now(), Instant.now());
        when(service.listarPorUsuario(eq("anonId"), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(m), PageRequest.of(0, 10), 1));

        ResponseEntity<ApiResponseModel<PageResponse<br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO>>> response = controller.listarPorUsuario("anonId", 0, 10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1", response.getBody().getData().getContent().get(0).getId());
    }

    @Test
    void testBuscarPorId() {
        CargaDeTrabalhoModel m = new CargaDeTrabalhoModel("1", 4, 3, 2, "anonId", Instant.now(), Instant.now());
        when(service.buscarPorId("1")).thenReturn(Optional.of(m));

        ResponseEntity<ApiResponseModel<br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO>> response = controller.buscarPorId("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("1", response.getBody().getData().getId());
    }

    @Test
    void testAtualizar() {
        CargaDeTrabalhoRequestDTO req = new CargaDeTrabalhoRequestDTO();
        req.setAvaliacaoCarga(3);
        req.setImpactoQualidadeVida(4);
        req.setHorasExtras(2);
        CargaDeTrabalhoModel existente = new CargaDeTrabalhoModel("456", 4, 3, 2, "anonId", Instant.now(), Instant.now());
        CargaDeTrabalhoModel salvo = new CargaDeTrabalhoModel("456", 3, 4, 2, "anonId", Instant.now(), Instant.now());
        when(service.buscarPorId("456")).thenReturn(Optional.of(existente));
        when(service.atualizar(eq("456"), any())).thenReturn(salvo);

        ResponseEntity<ApiResponseModel<br.com.softtek.challengersofttek.dto.cargaDeTrabalho.CargaDeTrabalhoResponseDTO>> response = controller.atualizar("456", req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("456", response.getBody().getData().getId());
        assertEquals(3, response.getBody().getData().getAvaliacaoCarga());
    }

    @Test
    void testDeletar() {
        CargaDeTrabalhoModel existente = new CargaDeTrabalhoModel("456", 4, 3, 2, "anonId", Instant.now(), Instant.now());
        when(service.buscarPorId("456")).thenReturn(Optional.of(existente));

        ResponseEntity<ApiResponseModel<Void>> response = controller.deletar("456");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertEquals(204, response.getBody().getStatus());
        assertEquals("Fator deletado com sucesso", response.getBody().getMessage());
    }

    @Test
    void testMetricsMensais() {
        CargaTrabalhoMensaisDTO dto = new CargaTrabalhoMensaisDTO(
                Instant.now(), Instant.now(), 2025, 9,
                new CargaTrabalhoMensaisDTO.WorkloadMetrics(3.5, "Média", "Média"),
                new CargaTrabalhoMensaisDTO.FreqMetrics(2.8, "Leve", "Às vezes"),
                new CargaTrabalhoMensaisDTO.FreqMetrics(1.2, "Muito Leve", "Raramente")
        );
        when(service.metricsDoMes(any(), any())).thenReturn(dto);

        ResponseEntity<ApiResponseModel<CargaTrabalhoMensaisDTO>> response = controller.metricsMensais(2025, 9);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2025, response.getBody().getData().ano());
        assertEquals(9, response.getBody().getData().mes());
    }
}
