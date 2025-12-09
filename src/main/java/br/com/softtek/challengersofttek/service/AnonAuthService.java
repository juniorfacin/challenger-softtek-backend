// src/main/java/br/com/softtek/challengersofttek/service/AnonAuthService.java
package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.model.AnonUserModel;
import br.com.softtek.challengersofttek.repository.AnonUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnonAuthService {

    private final AnonUserRepository repo;

    @Value("${app.anon.hmacSecret:change-me}")
    private String hmacSecret;

    private static final SecureRandom RNG = new SecureRandom();

    public record TokenResponse(String token, String userId) {}

    public TokenResponse start() {
        String token = newToken();
        String hash = hmac(token);
        AnonUserModel u = new AnonUserModel(null, hash,    true,   LocalDateTime.now(), LocalDateTime.now(), null);
        u = repo.save(u);
        log.info("Anon user criado: {}", u.getId());
        return new TokenResponse(token, u.getId());
    }

    public Optional<AnonUserModel> resolve(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        String hash = hmac(token);
        Optional<AnonUserModel> found = repo.findByTokenHashAndActiveTrue(hash);
        found.ifPresent(u -> {
            u.setLastSeenAt(LocalDateTime.now());
            repo.save(u);
        });
        return found;
    }

    public TokenResponse refresh(String oldToken) {
        AnonUserModel u = resolve(oldToken).orElseThrow(() -> new RuntimeException("Token inválido ou revogado"));
        String newToken = newToken();
        String newHash = hmac(newToken);
        u.setTokenHash(newHash);
        u.setLastSeenAt(LocalDateTime.now());
        repo.save(u);
        return new TokenResponse(newToken, u.getId());
    }

    public void revoke(String token) {
        AnonUserModel u = resolve(token).orElseThrow(() -> new RuntimeException("Token inválido ou já revogado"));
        u.setActive(false);
        try { u.setRevogadoEm(LocalDateTime.now()); } catch (NoSuchMethodError | Exception ignored) {}
        repo.save(u);
    }

    private String newToken() {
        byte[] b = new byte[32];
        RNG.nextBytes(b);
        return "anon_" + Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private String hmac(String token) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao calcular HMAC", e);
        }
    }
}
