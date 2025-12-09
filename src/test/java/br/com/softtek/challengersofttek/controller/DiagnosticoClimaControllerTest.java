package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.diagnosticoClima.DiagnosticoClimaRequestDTO;
import br.com.softtek.challengersofttek.dto.diagnosticoClima.DiagnosticoClimaResponseDTO;
import br.com.softtek.challengersofttek.dto.metrics.MetricsMensaisDTO;
import br.com.softtek.challengersofttek.exception.GlobalExceptionHandler;
import br.com.softtek.challengersofttek.model.DiagnosticoClimaModel;
import br.com.softtek.challengersofttek.service.DiagnosticoClimaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DiagnosticoClimaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DiagnosticoClimaService service;

    @InjectMocks
    private DiagnosticoClimaController controller;

    private ObjectMapper objectMapper;

    private DiagnosticoClimaRequestDTO requestDTO;
    private DiagnosticoClimaModel model;
    private final String ANON_USER_ID = "user123";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();

        requestDTO = new DiagnosticoClimaRequestDTO();
        requestDTO.setRelacionamentoChefe(4);
        requestDTO.setRelacionamentoColegas(5);
        requestDTO.setTratadoComRespeito(4);
        requestDTO.setRelacionamentoSaudavel(5);
        requestDTO.setLiberdadeExpressao(3);
        requestDTO.setSentirseAcolhido(4);
        requestDTO.setEspiritCooperacao(5);

        model = new DiagnosticoClimaModel();
        model.setId("test-id");
        model.setRelacionamentoChefe(4);
        model.setRelacionamentoColegas(5);
        model.setTratadoComRespeito(4);
        model.setRelacionamentoSaudavel(5);
        model.setLiberdadeExpressao(3);
        model.setSentirseAcolhido(4);
        model.setEspiritCooperacao(5);
        model.setUsuarioAnonimoId(ANON_USER_ID);
        model.setCreatedAt(Instant.now());
        model.setUpdatedAt(Instant.now());
    }

    @Test
    void testCriar_ComSucesso() throws Exception {
        // Arrange
        when(service.salvar(any())).thenReturn(model);

        // Act & Assert
        mockMvc.perform(post("/api/v1/diagnosticos-clima")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Diagnóstico criado com sucesso"))
                .andExpect(jsonPath("$.data.relacionamentoChefe").value(4))
                .andExpect(jsonPath("$.data.relacionamentoColegas").value(5))
                .andExpect(jsonPath("$.data.tratadoComRespeito").value(4))
                .andExpect(jsonPath("$.data.relacionamentoSaudavel").value(5))
                .andExpect(jsonPath("$.data.liberdadeExpressao").value(3))
                .andExpect(jsonPath("$.data.sentirseAcolhido").value(4))
                .andExpect(jsonPath("$.data.espiritCooperacao").value(5));

        verify(service).salvar(any());
    }

    @Test
    void testCriar_ComValidationError() throws Exception {
        // Arrange
        DiagnosticoClimaRequestDTO invalidDTO = new DiagnosticoClimaRequestDTO();
        invalidDTO.setRelacionamentoChefe(6); // Valor inválido (máximo é 5)
        invalidDTO.setRelacionamentoColegas(0); // Valor inválido (mínimo é 1)

        // Act & Assert
        mockMvc.perform(post("/api/v1/diagnosticos-clima")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());

        verify(service, never()).salvar(any());
    }

    @Test
    void testCriar_ComCamposNulos() throws Exception {
        // Arrange
        DiagnosticoClimaRequestDTO invalidDTO = new DiagnosticoClimaRequestDTO();
        // Todos os campos nulos

        // Act & Assert
        mockMvc.perform(post("/api/v1/diagnosticos-clima")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());

        verify(service, never()).salvar(any());
    }

    @Test
    void testListar_ComDados() throws Exception {
        // Arrange
        Page<DiagnosticoClimaModel> page = new PageImpl<>(Collections.singletonList(model));
        when(service.listar(any())).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Lista recuperada"))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content[0].id").value("test-id"))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(1));

        verify(service).listar(any());
    }

    @Test
    void testListar_SemDados() throws Exception {
        // Arrange
        Page<DiagnosticoClimaModel> emptyPage = new PageImpl<>(Collections.emptyList());
        when(service.listar(any())).thenReturn(emptyPage);

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.status").value(204))
                .andExpect(jsonPath("$.message").value("Nenhum diagnóstico encontrado"));

        verify(service).listar(any());
    }

    @Test
    void testListarPorUsuario_ComDados() throws Exception {
        // Arrange
        Page<DiagnosticoClimaModel> page = new PageImpl<>(Collections.singletonList(model));
        when(service.listarPorUsuario(eq(ANON_USER_ID), any())).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima/by-anon/{anonId}", ANON_USER_ID)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Registros encontrados"))
                .andExpect(jsonPath("$.data.content[0].usuarioAnonimoId").value(ANON_USER_ID));

        verify(service).listarPorUsuario(eq(ANON_USER_ID), any());
    }

    @Test
    void testListarPorUsuario_SemDados() throws Exception {
        // Arrange
        Page<DiagnosticoClimaModel> emptyPage = new PageImpl<>(Collections.emptyList());
        when(service.listarPorUsuario(eq(ANON_USER_ID), any())).thenReturn(emptyPage);

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima/by-anon/{anonId}", ANON_USER_ID))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.status").value(204))
                .andExpect(jsonPath("$.message").value("Nenhum registro encontrado"));

        verify(service).listarPorUsuario(eq(ANON_USER_ID), any());
    }

    @Test
    void testBuscarPorId_Encontrado() throws Exception {
        // Arrange
        when(service.buscarPorId("test-id")).thenReturn(Optional.of(model));

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima/{id}", "test-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Diagnóstico encontrado"))
                .andExpect(jsonPath("$.data.id").value("test-id"))
                .andExpect(jsonPath("$.data.relacionamentoChefe").value(4));

        verify(service).buscarPorId("test-id");
    }

    @Test
    void testBuscarPorId_NaoEncontrado() throws Exception {
        // Arrange
        when(service.buscarPorId("inexistente")).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima/{id}", "inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Diagnóstico com id inexistente não encontrado"));

        verify(service).buscarPorId("inexistente");
    }

    @Test
    void testAtualizar_ComSucesso() throws Exception {
        // Arrange
        when(service.buscarPorId("test-id")).thenReturn(Optional.of(model));
        when(service.atualizar(eq("test-id"), any())).thenReturn(model);

        // Act & Assert
        mockMvc.perform(put("/api/v1/diagnosticos-clima/{id}", "test-id")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Diagnóstico atualizado com sucesso"))
                .andExpect(jsonPath("$.data.id").value("test-id"));

        verify(service).buscarPorId("test-id");
        verify(service).atualizar(eq("test-id"), any());
    }

    @Test
    void testAtualizar_NaoEncontrado() throws Exception {
        // Arrange
        when(service.buscarPorId("inexistente")).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(put("/api/v1/diagnosticos-clima/{id}", "inexistente")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Diagnóstico com id inexistente não encontrado"));

        verify(service).buscarPorId("inexistente");
        verify(service, never()).atualizar(any(), any());
    }

    @Test
    void testAtualizar_ComValidationError() throws Exception {
        // Arrange
        DiagnosticoClimaRequestDTO invalidDTO = new DiagnosticoClimaRequestDTO();
        invalidDTO.setRelacionamentoChefe(6); // Valor inválido

        // Act & Assert
        mockMvc.perform(put("/api/v1/diagnosticos-clima/{id}", "test-id")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());

        verify(service, never()).atualizar(any(), any());
    }

    @Test
    void testDeletar_ComSucesso() throws Exception {
        // Arrange
        when(service.buscarPorId("test-id")).thenReturn(Optional.of(model));

        // Act & Assert
        mockMvc.perform(delete("/api/v1/diagnosticos-clima/{id}", "test-id"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.status").value(204))
                .andExpect(jsonPath("$.message").value("Diagnóstico deletado com sucesso"));

        verify(service).buscarPorId("test-id");
        verify(service).deletar("test-id");
    }

    @Test
    void testDeletar_NaoEncontrado() throws Exception {
        // Arrange
        when(service.buscarPorId("inexistente")).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(delete("/api/v1/diagnosticos-clima/{id}", "inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Diagnóstico com id inexistente não encontrado"));

        verify(service).buscarPorId("inexistente");
        verify(service, never()).deletar(any());
    }

    @Test
    void testMetricsMensais_SemParametros() throws Exception {
        // Arrange
        MetricsMensaisDTO metrics = new MetricsMensaisDTO(
                Instant.now(), Instant.now(), 2024, 9, 3.8, "Ambiente Saudável", "Neutro"
        );

        when(service.metricsDoMes(null, null)).thenReturn(metrics);

        // Act & Assert
        mockMvc.perform(get("/api/v1/diagnosticos-clima/metrics/month"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Métricas calculadas com sucesso"))
                .andExpect(jsonPath("$.data.resultado").value("Neutro"));

        verify(service).metricsDoMes(null, null);
    }
}
