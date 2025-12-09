package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.sinalDeAlerta.SinalDeAlertaRequestDTO;
import br.com.softtek.challengersofttek.dto.sinalDeAlerta.SinalDeAlertaResponseDTO;
import br.com.softtek.challengersofttek.mapper.SinalDeAlertaMapper;
import br.com.softtek.challengersofttek.model.SinalDeAlertaModel;
import br.com.softtek.challengersofttek.service.SinalDeAlertaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SinalDeAlertaControllerTest {

    private MockMvc mockMvc;
    @Mock
    private SinalDeAlertaService service;
    @InjectMocks
    private SinalDeAlertaController controller;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testSalvar() throws Exception {
        SinalDeAlertaRequestDTO request = new SinalDeAlertaRequestDTO();
        request.setSintoma(3);
        request.setSaudeMental(4);

        SinalDeAlertaModel model = new SinalDeAlertaModel();
        SinalDeAlertaModel salvo = new SinalDeAlertaModel();
        salvo.setId("1");
        salvo.setSintoma(3);
        salvo.setSaudeMental(4);
        salvo.setUsuarioAnonimoId("anon-xyz");
        salvo.setCreatedAt(Instant.now());
        salvo.setUpdatedAt(Instant.now());
        SinalDeAlertaResponseDTO response = new SinalDeAlertaResponseDTO();
        response.setId("1");
        response.setSintoma(3);
        response.setSaudeMental(4);
        response.setUsuarioAnonimoId("anon-xyz");
        response.setCreatedAt(salvo.getCreatedAt());
        response.setUpdatedAt(salvo.getUpdatedAt());

        try (var mocked = org.mockito.Mockito.mockStatic(SinalDeAlertaMapper.class)) {
            mocked.when(() -> SinalDeAlertaMapper.toModel(any(SinalDeAlertaRequestDTO.class))).thenReturn(model);
            mocked.when(() -> SinalDeAlertaMapper.toResponse(any(SinalDeAlertaModel.class))).thenReturn(response);
            when(service.salvar(any(SinalDeAlertaModel.class))).thenReturn(salvo);

            mockMvc.perform(post("/api/v1/sinais")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.id").value("1"))
                    .andExpect(jsonPath("$.data.sintoma").value(3))
                    .andExpect(jsonPath("$.data.saudeMental").value(4));
        }
    }

    @Test
    void testBuscarPorId() throws Exception {
        String id = "1";
        SinalDeAlertaModel model = new SinalDeAlertaModel();
        model.setId(id);
        SinalDeAlertaResponseDTO response = new SinalDeAlertaResponseDTO();
        response.setId(id);
        when(service.buscarPorId(id)).thenReturn(Optional.of(model));
        try (var mocked = org.mockito.Mockito.mockStatic(SinalDeAlertaMapper.class)) {
            mocked.when(() -> SinalDeAlertaMapper.toResponse(model)).thenReturn(response);
            mockMvc.perform(get("/api/v1/sinais/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(id));
        }
    }

    @Test
    void testListar() throws Exception {
        var model = new SinalDeAlertaModel();
        model.setId("1");
        var response = new SinalDeAlertaResponseDTO();
        response.setId("1");
        var page = new org.springframework.data.domain.PageImpl<>(java.util.List.of(model));
        when(service.listar(org.mockito.ArgumentMatchers.any())).thenReturn(page);
        try (var mocked = org.mockito.Mockito.mockStatic(SinalDeAlertaMapper.class)) {
            mocked.when(() -> SinalDeAlertaMapper.toResponse(model)).thenReturn(response);
            mockMvc.perform(get("/api/v1/sinais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value("1"));
        }
    }

    @Test
    void testListarPorUsuario() throws Exception {
        String anonId = "anon-123";
        var model = new SinalDeAlertaModel();
        model.setId("1");
        var response = new SinalDeAlertaResponseDTO();
        response.setId("1");
        var page = new org.springframework.data.domain.PageImpl<>(java.util.List.of(model));
        when(service.listarPorUsuario(org.mockito.ArgumentMatchers.eq(anonId), org.mockito.ArgumentMatchers.any())).thenReturn(page);
        try (var mocked = org.mockito.Mockito.mockStatic(SinalDeAlertaMapper.class)) {
            mocked.when(() -> SinalDeAlertaMapper.toResponse(model)).thenReturn(response);
            mockMvc.perform(get("/api/v1/sinais/by-anon/{anonId}", anonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value("1"));
        }
    }

    @Test
    void testAtualizar() throws Exception {
        String id = "1";
        SinalDeAlertaRequestDTO request = new SinalDeAlertaRequestDTO();
        request.setSintoma(5);
        request.setSaudeMental(4);

        SinalDeAlertaModel model = new SinalDeAlertaModel();
        SinalDeAlertaModel salvo = new SinalDeAlertaModel();
        salvo.setId(id);
        salvo.setSintoma(5);
        salvo.setSaudeMental(4);
        SinalDeAlertaResponseDTO response = new SinalDeAlertaResponseDTO();
        response.setId(id);
        response.setSintoma(5);
        response.setSaudeMental(4);

        when(service.buscarPorId(id)).thenReturn(Optional.of(model));
        when(service.atualizar(org.mockito.ArgumentMatchers.eq(id), org.mockito.ArgumentMatchers.any())).thenReturn(salvo);
        try (var mocked = org.mockito.Mockito.mockStatic(SinalDeAlertaMapper.class)) {
            mocked.when(() -> SinalDeAlertaMapper.toModel(request)).thenReturn(model);
            mocked.when(() -> SinalDeAlertaMapper.toResponse(salvo)).thenReturn(response);
            mockMvc.perform(put("/api/v1/sinais/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(id))
                    .andExpect(jsonPath("$.data.sintoma").value(5))
                    .andExpect(jsonPath("$.data.saudeMental").value(4));
        }
    }

    @Test
    void testDeletar() throws Exception {
        String id = "1";
        SinalDeAlertaModel model = new SinalDeAlertaModel();
        when(service.buscarPorId(id)).thenReturn(Optional.of(model));
        mockMvc.perform(delete("/api/v1/sinais/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.status").value(204));
    }

    @Test
    void testMetricsMensais() throws Exception {
        var sintomasMetrics = new br.com.softtek.challengersofttek.dto.metrics.SinaisAlertaMensaisDTO.QuestionMetrics(2.8, "Leve", "Às vezes");
        var produtividadeMetrics = new br.com.softtek.challengersofttek.dto.metrics.SinaisAlertaMensaisDTO.QuestionMetrics(3.4, "Média", "Regular");
        var metrics = new br.com.softtek.challengersofttek.dto.metrics.SinaisAlertaMensaisDTO(
                java.time.Instant.now(), java.time.Instant.now(), 2025, 10, sintomasMetrics, produtividadeMetrics);
        when(service.metricsDoMes(null, null)).thenReturn(metrics);
        mockMvc.perform(get("/api/v1/sinais/metrics/month"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
