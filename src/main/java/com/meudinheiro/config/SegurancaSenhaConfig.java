package com.meudinheiro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SegurancaSenhaConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Hash seguro (BCrypt) — senhas nunca ficam em texto puro.
        return new BCryptPasswordEncoder();
    }
}
