package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.dto.mapeamentoRisco.MapeamentoRiscoRequestDTO;
import br.com.softtek.challengersofttek.dto.mapeamentoRisco.MapeamentoRiscoResponseDTO;
import br.com.softtek.challengersofttek.mapper.MapeamentoRiscoMapper;
import br.com.softtek.challengersofttek.model.MapeamentoRiscoModel;
import br.com.softtek.challengersofttek.service.MapeamentoRiscoService;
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

class MapeamentoRiscoControllerTest {

    private MockMvc mockMvc;
    @Mock
    private MapeamentoRiscoService service;
    @InjectMocks
    private MapeamentoRiscoController controller;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testSalvar() throws Exception {
        MapeamentoRiscoRequestDTO request = new MapeamentoRiscoRequestDTO();
        request.setEmojiDoDia(2);
        request.setSentimentoHoje(3);

        MapeamentoRiscoModel model = new MapeamentoRiscoModel();
        MapeamentoRiscoModel salvo = new MapeamentoRiscoModel();
        salvo.setId("1");
        salvo.setEmojiDoDia(2);
        salvo.setSentimentoHoje(3);
        salvo.setUsuarioAnonimoId("anon-xyz");
        salvo.setCreatedAt(Instant.now());
        salvo.setUpdatedAt(Instant.now());
        MapeamentoRiscoResponseDTO response = new MapeamentoRiscoResponseDTO();
        response.setId("1");
        response.setEmojiDoDia(2);
        response.setSentimentoHoje(3);
        response.setUsuarioAnonimoId("anon-xyz");
        response.setCreatedAt(salvo.getCreatedAt());
        response.setUpdatedAt(salvo.getUpdatedAt());

        // Mock métodos estáticos do Mapper
        try (var mocked = org.mockito.Mockito.mockStatic(MapeamentoRiscoMapper.class)) {
            mocked.when(() -> MapeamentoRiscoMapper.toModel(any(MapeamentoRiscoRequestDTO.class))).thenReturn(model);
            mocked.when(() -> MapeamentoRiscoMapper.toResponse(any(MapeamentoRiscoModel.class))).thenReturn(response);
            when(service.salvar(any(MapeamentoRiscoModel.class))).thenReturn(salvo);

            mockMvc.perform(post("/api/v1/mapeamentos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.id").value("1"));
        }
    }

    @Test
    void testBuscarPorId() throws Exception {
        String id = "1";
        MapeamentoRiscoModel model = new MapeamentoRiscoModel();
        model.setId(id);
        MapeamentoRiscoResponseDTO response = new MapeamentoRiscoResponseDTO();
        response.setId(id);
        when(service.buscarPorId(id)).thenReturn(Optional.of(model));
        try (var mocked = org.mockito.Mockito.mockStatic(MapeamentoRiscoMapper.class)) {
            mocked.when(() -> MapeamentoRiscoMapper.toResponse(model)).thenReturn(response);
            mockMvc.perform(get("/api/v1/mapeamentos/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(id));
        }
    }

    @Test
    void testListar() throws Exception {
        var model = new MapeamentoRiscoModel();
        model.setId("1");
        var response = new MapeamentoRiscoResponseDTO();
        response.setId("1");
        var page = new org.springframework.data.domain.PageImpl<>(java.util.List.of(model));
        when(service.listar(org.mockito.ArgumentMatchers.any())).thenReturn(page);
        try (var mocked = org.mockito.Mockito.mockStatic(MapeamentoRiscoMapper.class)) {
            mocked.when(() -> MapeamentoRiscoMapper.toResponse(model)).thenReturn(response);
            mockMvc.perform(get("/api/v1/mapeamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value("1"));
        }
    }

    @Test
    void testAtualizar() throws Exception {
        String id = "1";
        MapeamentoRiscoRequestDTO request = new MapeamentoRiscoRequestDTO();
        request.setEmojiDoDia(4);
        request.setSentimentoHoje(5);

        MapeamentoRiscoModel model = new MapeamentoRiscoModel();
        MapeamentoRiscoModel salvo = new MapeamentoRiscoModel();
        salvo.setId(id);
        salvo.setEmojiDoDia(4);
        salvo.setSentimentoHoje(5);
        MapeamentoRiscoResponseDTO response = new MapeamentoRiscoResponseDTO();
        response.setId(id);
        response.setEmojiDoDia(4);
        response.setSentimentoHoje(5);

        when(service.buscarPorId(id)).thenReturn(Optional.of(model));
        when(service.atualizar(org.mockito.ArgumentMatchers.eq(id), org.mockito.ArgumentMatchers.any())).thenReturn(salvo);
        try (var mocked = org.mockito.Mockito.mockStatic(MapeamentoRiscoMapper.class)) {
            mocked.when(() -> MapeamentoRiscoMapper.toModel(request)).thenReturn(model);
            mocked.when(() -> MapeamentoRiscoMapper.toResponse(salvo)).thenReturn(response);
            mockMvc.perform(put("/api/v1/mapeamentos/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(id));
        }
    }

    @Test
    void testDeletar() throws Exception {
        String id = "1";
        MapeamentoRiscoModel model = new MapeamentoRiscoModel();
        when(service.buscarPorId(id)).thenReturn(Optional.of(model));
        mockMvc.perform(delete("/api/v1/mapeamentos/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.status").value(204));
    }

    @Test
    void testMetricsMensais() throws Exception {
        var emojiMetrics = new br.com.softtek.challengersofttek.dto.metrics.MapeamentoRiscoMensalDTO.EmojiMetrics(3.5, "Moderado", "Ansioso");
        var sentimentoMetrics = new br.com.softtek.challengersofttek.dto.metrics.MapeamentoRiscoMensalDTO.SentimentoMetrics(4.2, "Alta", "Estressado");
        var metrics = new br.com.softtek.challengersofttek.dto.metrics.MapeamentoRiscoMensalDTO(
                java.time.Instant.now(), java.time.Instant.now(), 2025, 10, emojiMetrics, sentimentoMetrics);
        when(service.metricsDoMes(null, null)).thenReturn(metrics);
        mockMvc.perform(get("/api/v1/mapeamentos/metrics/month"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
