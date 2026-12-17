package com.meudinheiro.repository;

import com.meudinheiro.domain.EmailDemo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailDemoRepository extends JpaRepository<EmailDemo, Long> {
    List<EmailDemo> findTop20ByDestinatarioIgnoreCaseOrderByEnviadoEmDesc(String destinatario);
}
