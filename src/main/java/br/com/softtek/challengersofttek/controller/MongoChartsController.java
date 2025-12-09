package br.com.softtek.challengersofttek.controller;

import br.com.softtek.challengersofttek.helpers.MongoChartsClient;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/v1/mongo-charts")
@RequiredArgsConstructor
public class MongoChartsController {

    private static final Logger logger = LoggerFactory.getLogger(MongoChartsController.class);

    private final MongoChartsClient mongoChartsClient;

    @Value("${mongocharts.baseurl:https://charts.mongodb.com/charts-softtek-challenge-ubgjred}")
    private String defaultBaseUrl;

    @Value("${mongocharts.charts.carga-trabalho:2cc78c25-3998-4f66-ab12-acd709c6a318}")
    private String cargaTrabalhoChartId;

    @Value("${mongocharts.charts.diagnostico-clima:e7944664-8de4-4f3a-be25-744aa35e3019}")
    private String diagnosticoClimaChartId;

    @Value("${mongocharts.charts.comunicacao:a8def785-edab-48ab-81a6-9cef98bcd36b}")
    private String comunicacaoChartId;

    @Value("${mongocharts.charts.lideranca:84bb7c5b-9533-40e8-a823-e4d8305dd86f}")
    private String liderancaChartId;

    @Value("${mongocharts.charts.mapeamento-risco:945e7f6f-b4fe-429f-99c2-3f1cd14ffc5a}")
    private String mapeamentoRiscoChartId;

    @Value("${mongocharts.charts.sinais-alerta:a8d50ac7-05f3-474d-9bd8-c48f843f25d4}")
    private String sinaisAlertaChartId;

    @GetMapping("/carga-trabalho")
    public ResponseEntity<String> getCargaTrabalhoChart() {
        logger.info("Acessando chart de Carga de Trabalho");
        return getChartResponse(cargaTrabalhoChartId, "Carga de Trabalho");
    }

    @GetMapping("/diagnostico-clima")
    public ResponseEntity<String> getDiagnosticoClimaChart() {
        logger.info("Acessando chart de Diagnóstico de Clima");
        return getChartResponse(diagnosticoClimaChartId, "Diagnóstico de Clima");
    }

    @GetMapping("/comunicacao")
    public ResponseEntity<String> getComunicacaoChart() {
        logger.info("Acessando chart de Comunicação");
        return getChartResponse(comunicacaoChartId, "Comunicação");
    }

    @GetMapping("/lideranca")
    public ResponseEntity<String> getLiderancaChart() {
        logger.info("Acessando chart de Relação de Liderança");
        return getChartResponse(liderancaChartId, "Relação de Liderança");
    }

    @GetMapping("/mapeamento-risco")
    public ResponseEntity<String> getMapeamentoRiscoChart() {
        logger.info("Acessando chart de Mapeamento de Risco");
        return getChartResponse(mapeamentoRiscoChartId, "Mapeamento de Risco");
    }

    @GetMapping("/sinais-alerta")
    public ResponseEntity<String> getSinaisAlertaChart() {
        logger.info("Acessando chart de Sinais de Alerta");
        return getChartResponse(sinaisAlertaChartId, "Sinais de Alerta");
    }

    @GetMapping
    public ResponseEntity<String> getAllChartsInfo() {
        logger.info("[DEBUG] Listando todos os charts disponíveis");

        String chartsInfo = """
            {
                "available_charts": [
                    {"endpoint": "/api/v1/mongo-charts/carga-trabalho", "description": "Chart de Carga de Trabalho"},
                    {"endpoint": "/api/v1/mongo-charts/diagnostico-clima", "description": "Chart de Diagnóstico de Clima"},
                    {"endpoint": "/api/v1/mongo-charts/comunicacao", "description": "Chart de Comunicação"},
                    {"endpoint": "/api/v1/mongo-charts/lideranca", "description": "Chart de Relação de Liderança"},
                    {"endpoint": "/api/v1/mongo-charts/mapeamento-risco", "description": "Chart de Mapeamento de Risco"},
                    {"endpoint": "/api/v1/mongo-charts/sinais-alerta", "description": "Chart de Sinais de Alerta"}
                ]
            }
            """;

        return ResponseEntity.ok()
            .header("Content-Type", "application/json")
            .body(chartsInfo);
    }

    private ResponseEntity<String> getChartResponse(String chartId, String chartType) {
        if (chartId == null || chartId.isEmpty()) {
            logger.error("Chart ID não configurado para: {}", chartType);
            return ResponseEntity.badRequest().body("Chart ID não configurado para: " + chartType);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = null;

        if (authentication != null && authentication.getPrincipal() != null) {
            userEmail = authentication.getName();
            logger.info("Usuário autenticado: {} acessando chart: {}", userEmail, chartType);
        }

        if (userEmail == null || userEmail.isEmpty()) {
            logger.error("Acesso negado: usuário não autenticado para chart: {}", chartType);
            return ResponseEntity.status(401).body("Usuário não autenticado.");
        }

        try {
            ResponseEntity<String> response = mongoChartsClient.getChart(defaultBaseUrl, chartId, userEmail);
            logger.info("Chart {} retornado com sucesso para usuário: {}", chartType, userEmail);
            return response;
        } catch (Exception e) {
            logger.error("Erro ao acessar chart {}: {}", chartType, e.getMessage(), e);
            return ResponseEntity.status(500).body("Erro interno ao acessar chart " + chartType + ": " + e.getMessage());
        }
    }

    private String getChartIdByType(String chartType) {
        return switch (chartType.toLowerCase()) {
            case "carga-trabalho" -> cargaTrabalhoChartId;
            case "diagnostico-clima" -> diagnosticoClimaChartId;
            case "comunicacao" -> comunicacaoChartId;
            case "lideranca" -> liderancaChartId;
            case "mapeamento-risco" -> mapeamentoRiscoChartId;
            case "sinais-alerta" -> sinaisAlertaChartId;
            default -> null;
        };
    }
}
