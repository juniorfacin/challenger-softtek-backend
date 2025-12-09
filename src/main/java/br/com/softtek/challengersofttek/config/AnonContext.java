// src/main/java/br/com/softtek/challengersofttek/config/AnonContext.java
package br.com.softtek.challengersofttek.config;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AnonContext {
    private static final Logger logger = LoggerFactory.getLogger(AnonContext.class);

    public String currentAnonUserId() {
        logger.info("Obtendo o ID do usuário anônimo da requisição atual");
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            logger.warn("ServletRequestAttributes está nulo");
            return null;
        }
        Object v = attrs.getRequest().getAttribute(AnonTokenFilter.REQ_ATTR_ANON_ID);
        String anonId = v != null ? v.toString() : null;
        logger.info("ID do usuário anônimo: {}", anonId);
        return anonId;
    }
}
