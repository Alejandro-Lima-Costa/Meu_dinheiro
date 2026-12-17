package com.meudinheiro.config;

import com.meudinheiro.domain.Usuario;
import com.meudinheiro.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cria um usuário de demonstração já verificado para facilitar a apresentação.
 */
@Configuration
public class UsuarioInicialConfig {

    private static final Logger log = LoggerFactory.getLogger(UsuarioInicialConfig.class);

    @Bean
    CommandLineRunner criarUsuarioDemo(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String email = "demo@meudinheiro.com";
            if (!usuarioRepository.existsByEmailIgnoreCase(email)) {
                Usuario usuario = new Usuario("Usuário Demonstração", email, passwordEncoder.encode("Demo@123"));
                usuario.setEmailVerificado(true);
                usuarioRepository.save(usuario);
                log.info("Usuário demo criado: {} / senha: {}", email, "Demo@123");
            }
        };
    }
}
