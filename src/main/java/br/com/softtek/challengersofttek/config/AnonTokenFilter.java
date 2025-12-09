package br.com.softtek.challengersofttek.config;

import br.com.softtek.challengersofttek.service.AnonAuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AnonTokenFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(AnonTokenFilter.class);
    public static final String REQ_ATTR_ANON_ID = "anonUserId";
    private final AnonAuthService auth;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res, @NonNull FilterChain chain)
            throws ServletException, IOException {
        String uri = req.getRequestURI();

        if (uri.contains("mapeamentos") || uri.contains("mongo-charts") || uri.contains("hr/analytics")) {
            StringBuilder headersLog = new StringBuilder();
            req.getHeaderNames().asIterator().forEachRemaining(h ->
                headersLog.append(h).append(": ").append(req.getHeader(h)).append("; ")
            );
            logger.debug("Headers recebidos: {}", headersLog);
        }

        if (uri.startsWith("/static/") || uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/")) {
            chain.doFilter(req, res);
            return;
        }

        // Prioridade: X-ANON-TOKEN > x-anon-token > Authorization
        String token = null;
        String xAnonToken = req.getHeader("X-ANON-TOKEN");
        String xAnonTokenLower = req.getHeader("x-anon-token");
        String authHeader = req.getHeader("Authorization");


        if (xAnonToken != null && !xAnonToken.isBlank()) {
            token = xAnonToken;
            logger.info("Usando X-ANON-TOKEN como token principal");
        } else if (xAnonTokenLower != null && !xAnonTokenLower.isBlank()) {
            token = xAnonTokenLower;
            logger.info("Usando x-anon-token (lowercase) como token principal");
        } else if (authHeader != null && !authHeader.isBlank()) {
            token = authHeader;
            logger.info("Usando Authorization header como token principal");
        }

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7).trim();
            logger.info("Removido prefixo Bearer do token");
        }

        logger.info("Token final para processamento: {}",
            token != null && !token.isBlank() ?
                "presente (tamanho: " + token.length() + ")" : "ausente ou vazio");

        try {
            if (token != null && !token.isBlank()) {
                logger.info("Tentando resolver token anônimo...");
                Optional<br.com.softtek.challengersofttek.model.AnonUserModel> userOpt = auth.resolve(token);

                if (userOpt.isPresent()) {
                    String userId = userOpt.get().getId();
                    req.setAttribute(REQ_ATTR_ANON_ID, userId);
                    logger.info("✓ Usuário anônimo identificado e adicionado à requisição: {}", userId);
                } else {
                    logger.warn("✗ Token anônimo não foi resolvido - token inválido ou usuário não encontrado para token: {}",
                        token.length() > 10 ? token.substring(0, 10) + "..." : token);
                }
            } else {
                logger.warn("✗ Nenhum token válido encontrado nos headers Authorization, X-ANON-TOKEN ou x-anon-token");
            }

            chain.doFilter(req, res);
        } catch (Exception e) {
            logger.error("ERRO CRÍTICO no AnonTokenFilter para URI {}: {}", uri, e.getMessage(), e);
            throw e;
        }
    }
}
