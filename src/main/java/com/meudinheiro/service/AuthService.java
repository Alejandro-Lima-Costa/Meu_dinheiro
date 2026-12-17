package com.meudinheiro.service;

import com.meudinheiro.domain.TokenRecuperacaoSenha;
import com.meudinheiro.domain.Usuario;
import com.meudinheiro.repository.TokenRecuperacaoSenhaRepository;
import com.meudinheiro.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;

/**
 * Serviço de autenticação: cadastro, verificação de e-mail e recuperação de senha.
 * Regras de estado ficam nas entidades de domínio (encapsulamento); aqui há a orquestração.
 */
@Service
public class AuthService {

    /** Resultado da verificação: falhas esperadas não lançam exceção para não reverter a contagem de tentativas. */
    public enum ResultadoVerificacao { SUCESSO, INCORRETO, EXPIRADO, BLOQUEADO }

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final Pattern CODIGO_PATTERN = Pattern.compile("^\\d{6}$");

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacaoSenhaRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.auth.codigo-minutos:10}")
    private int codigoMinutos;

    @Value("${app.auth.reset-minutos:15}")
    private int resetMinutos;

    public AuthService(UsuarioRepository usuarioRepository,
                       TokenRecuperacaoSenhaRepository tokenRepository,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public Usuario registrar(String nome, String email, String senha) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome completo.");
        }
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        }
        String emailNormalizado = normalizarEmail(email);
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }
        Usuario usuario = new Usuario(nome.trim(), emailNormalizado, passwordEncoder.encode(senha));
        usuarioRepository.save(usuario);
        reenviarCodigo(emailNormalizado);
        return usuario;
    }

    @Transactional
    public void reenviarCodigo(String email) {
        Usuario usuario = buscarUsuario(email);
        if (usuario.isEmailVerificado()) {
            throw new IllegalStateException("Este e-mail já foi verificado. Faça login.");
        }
        String codigo = usuario.gerarCodigoVerificacao(codigoMinutos, random);
        usuarioRepository.save(usuario);
        emailService.enviar(usuario.getEmail(),
                "Meu Dinheiro - Código de verificação",
                "Seu código de verificação é: " + codigo + "\nVálido por " + codigoMinutos + " minutos.");
    }

    @Transactional
    public ResultadoVerificacao verificarEmail(String email, String codigo) {
        validarCodigo(codigo);
        Usuario usuario = buscarUsuario(email);
        if (usuario.isEmailVerificado()) {
            throw new IllegalStateException("E-mail já verificado. Faça login.");
        }
        if (usuario.isCodigoExpirado()) {
            return ResultadoVerificacao.EXPIRADO;
        }
        if (usuario.isCodigoBloqueadoPorTentativas()) {
            return ResultadoVerificacao.BLOQUEADO;
        }
        boolean ok = usuario.verificarCodigo(codigo.trim());
        usuarioRepository.save(usuario); // persiste tentativa (correta ou incorreta)
        return ok ? ResultadoVerificacao.SUCESSO : ResultadoVerificacao.INCORRETO;
    }

    @Transactional
    public void solicitarRecuperacao(String email) {
        Usuario usuario;
        try {
            usuario = buscarUsuario(email);
        } catch (IllegalArgumentException e) {
            // Não revela se o e-mail existe (boas práticas de segurança)
            log.warn("Solicitação de recuperação para e-mail não cadastrado");
            return;
        }
        String token = gerarTokenAleatorio();
        TokenRecuperacaoSenha recovery = new TokenRecuperacaoSenha(usuario, hashToken(token), resetMinutos);
        tokenRepository.save(recovery);
        emailService.enviar(usuario.getEmail(),
                "Meu Dinheiro - Recuperação de senha",
                "Use este código para redefinir sua senha: " + token + "\nVálido por " + resetMinutos + " minutos.");
    }

    @Transactional(readOnly = true)
    public boolean isCodigoRecuperacaoValido(String email, String token) {
        validarCodigo(token);
        try {
            Usuario usuario = buscarUsuario(email);
            String hash = hashToken(token);
            return tokenRepository.findTop5ByUsuarioOrderByCriadoEmDesc(usuario).stream()
                    .anyMatch(t -> t.isValid(hash));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Transactional
    public void redefinirSenha(String email, String token, String novaSenha) {
        validarCodigo(token);
        if (novaSenha == null || novaSenha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        }
        Usuario usuario = buscarUsuario(email);
        String hash = hashToken(token);
        TokenRecuperacaoSenha recovery = tokenRepository.findTop5ByUsuarioOrderByCriadoEmDesc(usuario).stream()
                .filter(t -> t.isValid(hash))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Código inválido ou expirado. Solicite uma nova recuperação."));
        usuario.setSenhaHash(passwordEncoder.encode(novaSenha));
        recovery.marcarComoUsado();
        usuarioRepository.save(usuario);
        tokenRepository.save(recovery);
    }

    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmailIgnoreCase(normalizarEmail(email));
    }

    public Usuario buscarUsuario(String email) {
        String emailNormalizado = normalizarEmail(email);
        return usuarioRepository.findByEmailIgnoreCase(emailNormalizado)
                .orElseThrow(() -> new IllegalArgumentException("E-mail não encontrado."));
    }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Informe o e-mail.");
        }
        return email.trim().toLowerCase();
    }

    private String gerarTokenAleatorio() {
        // 6 dígitos numéricos para facilitar digitação na tela
        return String.valueOf(100000 + random.nextInt(900000));
    }

    private void validarCodigo(String codigo) {
        if (codigo == null || !CODIGO_PATTERN.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException("Digite um código de 6 dígitos.");
        }
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((token == null ? "" : token).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Erro ao processar token de recuperação.", e);
        }
    }
}
