package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.comunicacao.ComunicacaoRequestDTO;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.exception.ResourceNotFoundException;
import br.com.softtek.challengersofttek.model.ComunicacaoModel;
import br.com.softtek.challengersofttek.service.ComunicacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComunicacaoControllerTest {

    @Mock
    private ComunicacaoService service;

    @InjectMocks
    private ComunicacaoController controller;

    private ComunicacaoRequestDTO requestDTO;
    private ComunicacaoModel model;

    @BeforeEach
    void setUp() {
        requestDTO = new ComunicacaoRequestDTO();
        requestDTO.setOrientacoesClaras(4);
        requestDTO.setComunicacaoAberta(3);
        requestDTO.setInformacoesEficientes(5);
        requestDTO.setClarezaMetas(4);

        model = new ComunicacaoModel();
        model.setId("test-id");
        model.setOrientacoesClaras(4);
        model.setComunicacaoAberta(3);
        model.setInformacoesEficientes(5);
        model.setClarezaMetas(4);
        model.setUsuarioAnonimoId("user123");
        model.setCreatedAt(Instant.now());
        model.setUpdatedAt(Instant.now());
    }

    @Test
    void testSalvar_ComDadosValidos_DeveRetornarStatus201() {
        // Arrange
        when(service.salvar(any(ComunicacaoModel.class))).thenReturn(model);

        // Act
        ResponseEntity<?> response = controller.salvar(requestDTO);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(service, times(1)).salvar(any(ComunicacaoModel.class));
    }

    @Test
    void testListar_ComDados_DeveRetornarStatus200() {
        // Arrange
        List<ComunicacaoModel> models = Arrays.asList(model);
        Page<ComunicacaoModel> page = new PageImpl<>(models, PageRequest.of(0, 10), 1);
        when(service.listar(any())).thenReturn(page);

        // Act
        ResponseEntity<?> response = controller.listar(0, 10);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).listar(any());
    }

    @Test
    void testListar_SemDados_DeveRetornarStatus204() {
        // Arrange
        Page<ComunicacaoModel> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(service.listar(any())).thenReturn(emptyPage);

        // Act
        ResponseEntity<?> response = controller.listar(0, 10);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service, times(1)).listar(any());
    }

    @Test
    void testListarPorUsuario_ComDados_DeveRetornarStatus200() {
        // Arrange
        List<ComunicacaoModel> models = Arrays.asList(model);
        Page<ComunicacaoModel> page = new PageImpl<>(models, PageRequest.of(0, 10), 1);
        when(service.listarPorUsuario(eq("user123"), any())).thenReturn(page);

        // Act
        ResponseEntity<?> response = controller.listarPorUsuario("user123", 0, 10);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).listarPorUsuario(eq("user123"), any());
    }

    @Test
    void testListarPorUsuario_SemDados_DeveRetornarStatus204() {
        // Arrange
        Page<ComunicacaoModel> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(service.listarPorUsuario(eq("user123"), any())).thenReturn(emptyPage);

        // Act
        ResponseEntity<?> response = controller.listarPorUsuario("user123", 0, 10);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service, times(1)).listarPorUsuario(eq("user123"), any());
    }

    @Test
    void testBuscarPorId_ComIdExistente_DeveRetornarStatus200() {
        // Arrange
        when(service.buscarPorId("test-id")).thenReturn(Optional.of(model));

        // Act
        ResponseEntity<?> response = controller.buscarPorId("test-id");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).buscarPorId("test-id");
    }

    @Test
    void testBuscarPorId_ComIdInexistente_DeveLancarExcecao() {
        // Arrange
        when(service.buscarPorId("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> controller.buscarPorId("invalid-id"));
        verify(service, times(1)).buscarPorId("invalid-id");
    }

    @Test
    void testAtualizar_ComDadosValidos_DeveRetornarStatus200() {
        // Arrange
        when(service.buscarPorId("test-id")).thenReturn(Optional.of(model));
        when(service.atualizar(eq("test-id"), any(ComunicacaoModel.class))).thenReturn(model);

        // Act
        ResponseEntity<?> response = controller.atualizar("test-id", requestDTO);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).buscarPorId("test-id");
        verify(service, times(1)).atualizar(eq("test-id"), any(ComunicacaoModel.class));
    }

    @Test
    void testAtualizar_ComIdInexistente_DeveLancarExcecao() {
        // Arrange
        when(service.buscarPorId("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> controller.atualizar("invalid-id", requestDTO));
        verify(service, times(1)).buscarPorId("invalid-id");
        verify(service, never()).atualizar(anyString(), any(ComunicacaoModel.class));
    }

    @Test
    void testDeletar_ComIdExistente_DeveRetornarStatus204() {
        // Arrange
        when(service.buscarPorId("test-id")).thenReturn(Optional.of(model));
        doNothing().when(service).deletar("test-id");

        // Act
        ResponseEntity<?> response = controller.deletar("test-id");

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service, times(1)).buscarPorId("test-id");
        verify(service, times(1)).deletar("test-id");
    }

    @Test
    void testDeletar_ComIdInexistente_DeveLancarExcecao() {
        // Arrange
        when(service.buscarPorId("invalid-id")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> controller.deletar("invalid-id"));
        verify(service, times(1)).buscarPorId("invalid-id");
        verify(service, never()).deletar(anyString());
    }

    @Test
    void testMetricsMensais_DeveRetornarStatus200() {
        // Arrange
        MetricsMensaisDTO metricsDTO = new MetricsMensaisDTO(
                Instant.now(), Instant.now(), 2024, 9, 4.2, "Ambiente Saudável", "Concordo"
        );
        when(service.metricsDoMes(2024, 9)).thenReturn(metricsDTO);

        // Act
        ResponseEntity<?> response = controller.metricsMensais(2024, 9);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).metricsDoMes(2024, 9);
    }

    @Test
    void testMetricsMensais_SemParametros_DeveUsarMesAtual() {
        // Arrange
        MetricsMensaisDTO metricsDTO = new MetricsMensaisDTO(
                Instant.now(), Instant.now(), 2024, 9, 3.8, "Zona de Alerta", "Neutro"
        );
        when(service.metricsDoMes(null, null)).thenReturn(metricsDTO);

        // Act
        ResponseEntity<?> response = controller.metricsMensais(null, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).metricsDoMes(null, null);
    }
}
