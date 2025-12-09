package br.com.softtek.challengersofttek.helpers;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class MongoChartsClient {
    private static final Logger logger = LoggerFactory.getLogger(MongoChartsClient.class);

    private final RestTemplate restTemplate;

    public MongoChartsClient() {
        // Cria RestTemplate no construtor, evitando problemas no PostConstruct
        this.restTemplate = new RestTemplate();
        logger.info("RestTemplate criado no construtor do MongoChartsClient");
    }

    public ResponseEntity<String> getChart(String baseUrl, String chartId, String jwtToken) {
        logger.info("BaseUrl: {}", baseUrl);
        logger.info("ChartId: {}", chartId);

        return generatePublicChartResponse(baseUrl, chartId);
    }

    private ResponseEntity<String> generatePublicDashboardResponse(String baseUrl, String dashboardId) {
        logger.info("=== GERANDO HTML COM MONGODB CHARTS PÚBLICO ===");

        String embedHtml = generatePublicEmbedHtml(baseUrl, dashboardId);

        return ResponseEntity.ok()
            .header("Content-Type", "text/html; charset=utf-8")
            .header("X-Frame-Options", "SAMEORIGIN")
            .header("Access-Control-Allow-Origin", "*")
            .body(embedHtml);
    }

    private ResponseEntity<String> generatePublicChartResponse(String baseUrl, String chartId) {

        String embedHtml = generatePublicChartHtml(baseUrl, chartId);

        return ResponseEntity.ok()
            .header("Content-Type", "text/html; charset=utf-8")
            .header("X-Frame-Options", "SAMEORIGIN")
            .header("Access-Control-Allow-Origin", "*")
            .body(embedHtml);
    }

    private boolean isValidChartsResponse(String body) {
        if (body == null || body.trim().isEmpty()) return false;

        // Verificar se não contém mensagens de erro de serviço ou warnings
        boolean hasServiceErrors = body.toLowerCase().contains("service unavailable") ||
                body.toLowerCase().contains("503") ||
                body.toLowerCase().contains("error") ||
                body.contains("Please beware when making changes") ||
                body.contains("WARNING") ||
                body.contains("can break Charts app") ||
                body.contains("Dashboard Embedding Settings") ||
                body.contains("João Pedro's Dashboard");

        // Para dashboard público, aceitar se contém estrutura HTML básica do Charts
        boolean hasValidContent = body.contains("<!DOCTYPE html") &&
                                (body.contains("charts") || body.contains("mongodb")) &&
                                !hasServiceErrors;

        logger.info("Análise da resposta - hasServiceErrors: {}, hasValidContent: {}", hasServiceErrors, hasValidContent);

        return hasValidContent;
    }

    private String generatePublicEmbedHtml(String baseUrl, String dashboardId) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="pt-BR">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>MongoDB Charts - Dashboard</title>
                <script src="https://unpkg.com/@mongodb-js/charts-embed-dom"></script>
            </head>
            <body>
                <div id="charts-embed"></div>
                <script>
                    const ChartsEmbedSDK = window.ChartsEmbedSDK;
                    const sdk = new ChartsEmbedSDK({ baseUrl: '%s' });
                    const dashboard = sdk.createDashboard({
                        dashboardId: '%s',
                        height: '100%%',
                        width: '100%%',
                        theme: 'light',
                        autoRefresh: true
                    });
                    dashboard.render(document.getElementById('charts-embed'))
                        .then(() => console.log('Dashboard carregado com sucesso'))
                        .catch(error => console.error('Erro ao carregar dashboard:', error));
                </script>
            </body>
            </html>
            """, baseUrl, dashboardId);
    }

    private String generatePublicChartHtml(String baseUrl, String chartId) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="pt-BR">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>MongoDB Charts - Chart</title>
                <script src="https://unpkg.com/@mongodb-js/charts-embed-dom"></script>
            </head>
            <body>
                <div id="chart-embed"></div>
                <script>
                    const ChartsEmbedSDK = window.ChartsEmbedSDK;
                    const sdk = new ChartsEmbedSDK({ baseUrl: '%s' });
                    const chart = sdk.createChart({
                        chartId: '%s',
                        height: '100%%',
                        width: '100%%',
                        theme: 'light',
                        autoRefresh: true
                    });
                    chart.render(document.getElementById('chart-embed'))
                        .then(() => console.log('Chart carregado com sucesso'))
                        .catch(error => console.error('Erro ao carregar chart:', error));
                </script>
            </body>
            </html>
            """, baseUrl, chartId);
    }
}
