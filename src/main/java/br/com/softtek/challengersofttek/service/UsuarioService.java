package br.com.softtek.challengersofttek.service;

import br.com.softtek.challengersofttek.dto.usuario.UsuarioRequestDTO;
import br.com.softtek.challengersofttek.dto.usuario.UsuarioResponseDTO;
import br.com.softtek.challengersofttek.enums.RoleEnums;
import br.com.softtek.challengersofttek.mapper.UsuarioMapper;
import br.com.softtek.challengersofttek.model.UsuarioModel;
import br.com.softtek.challengersofttek.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private static final Logger logger = LoggerFactory.getLogger(UsuarioService.class);
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final AuditLogService auditLogService;
    private final String JWT_SECRET_BASE64 = "YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXpBQkNERUZHSElKS0xNTk9QUVJTVFVWV1hZWjAxMjM0NTY3ODk=";
    private final SecretKey jwtSecretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(JWT_SECRET_BASE64));

    public UsuarioResponseDTO criarUsuario(UsuarioRequestDTO dto) {
        logger.info("Tentativa de registro de usuário com email: {}", dto.getEmail());
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            logger.warn("Falha no registro: email {} já existe", dto.getEmail());
            throw new RuntimeException("Email já existe");
        }

        String senhaHash = hashSenha(dto.getSenha());
        String token = null;
        UsuarioModel usuario = usuarioMapper.toModel(dto, token, senhaHash);
        usuario = usuarioRepository.save(usuario);
        logger.info("Usuário registrado com sucesso: {}", usuario.getEmail());
        auditLogService.logSave(usuario.getEmail(), "CREATE", "Usuario", usuario.getId(), null, usuario);
        return usuarioMapper.toResponseDTO(usuario);
    }

    public UsuarioResponseDTO autenticar(String email, String senha) {
        logger.info("Tentativa de autenticação para email: {}", email);
        UsuarioModel usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.warn("Autenticação falhou: email {} não encontrado", email);
                    return new RuntimeException("Credenciais inválidas");
                });

        String senhaHash = hashSenha(senha);
        if (!usuario.getSenha().equals(senhaHash)) {
            logger.warn("Autenticação falhou: senha inválida para email {}", email);
            throw new RuntimeException("Credenciais inválidas");
        }

        String token = gerarTokenJWT(email);
        logger.info("Login realizado com sucesso para email: {}", email);
        return usuarioMapper.toResponseDTO(usuario.toBuilder().token(token).build());
    }

    private String hashSenha(String senha) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(senha.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            logger.error("Erro ao hashear senha: {}", e.getMessage());
            throw new RuntimeException("Erro ao hashear senha", e);
        }
    }

    private String gerarTokenJWT(String email) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        long expMillis = nowMillis + 43200000; // 12 horas em millisegundos
        Date exp = new Date(expMillis);

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(jwtSecretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validarToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtSecretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            logger.warn("Falha na validação do token JWT com HS256: {}", e.getMessage());
            return false;
        }
    }

    public String obterEmailDoToken(String token) {
        try {
            String email = Jwts.parserBuilder()
                    .setSigningKey(jwtSecretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
            logger.info("Email extraído do token JWT: {}", email);
            return email;
        } catch (Exception e) {
            logger.error("Erro ao extrair email do token JWT: {}", e.getMessage());
            throw new RuntimeException("Token inválido");
        }
    }

    public void deletarUsuario(String id) {
        logger.info("Deletando usuário id: {}", id);
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuarioRepository.delete(usuario);
        logger.info("Usuário deletado com sucesso: {}", usuario.getEmail());
        auditLogService.logSave(usuario.getEmail(), "DELETE", "Usuario", usuario.getId(), usuario, null);
    }

    public UsuarioResponseDTO atualizarUsuario(String id, UsuarioRequestDTO dto) {
        logger.info("Iniciando atualização do usuário id: {}", id);

        UsuarioModel usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Usuário não encontrado para atualização: {}", id);
                    return new RuntimeException("Usuário não encontrado");
                });

        if (!usuarioExistente.getEmail().equals(dto.getEmail()) &&
            usuarioRepository.existsByEmail(dto.getEmail())) {
            logger.warn("Falha na atualização: email {} já existe", dto.getEmail());
            throw new RuntimeException("Email já existe");
        }

        UsuarioModel estadoAnterior = UsuarioModel.builder()
                .id(usuarioExistente.getId())
                .nome(usuarioExistente.getNome())
                .email(usuarioExistente.getEmail())
                .senha(usuarioExistente.getSenha())
                .role(usuarioExistente.getRole())
                .token(usuarioExistente.getToken())
                .build();

        usuarioExistente.setNome(dto.getNome());
        usuarioExistente.setEmail(dto.getEmail());
        usuarioExistente.setRole(dto.getRole());

        if (dto.getSenha() != null && !dto.getSenha().isEmpty()) {
            String senhaHash = hashSenha(dto.getSenha());
            usuarioExistente.setSenha(senhaHash);
            logger.info("Senha atualizada para o usuário: {}", dto.getEmail());
        }

        UsuarioModel usuarioSalvo = usuarioRepository.save(usuarioExistente);

        auditLogService.logSave(
                usuarioSalvo.getEmail(),
                "UPDATE",
                "Usuario",
                id,
                estadoAnterior,
                usuarioSalvo
        );

        logger.info("Usuário atualizado com sucesso: {}", usuarioSalvo.getEmail());
        return usuarioMapper.toResponseDTO(usuarioSalvo);
    }

    public UsuarioResponseDTO buscarUsuarioPorId(String id) {
        logger.info("Buscando usuário por id: {}", id);
        UsuarioModel usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Usuário não encontrado: {}", id);
                    return new RuntimeException("Usuário não encontrado");
                });
        return usuarioMapper.toResponseDTO(usuario);
    }

    public RoleEnums obterRolePorEmail(String email) {
    return usuarioRepository.findByEmail(email)
            .map(UsuarioModel::getRole)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
}

}