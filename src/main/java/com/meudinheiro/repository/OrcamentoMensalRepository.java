package com.meudinheiro.repository;

import com.meudinheiro.domain.OrcamentoMensal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrcamentoMensalRepository extends JpaRepository<OrcamentoMensal, Long> {
    List<OrcamentoMensal> findByMesReferenciaOrderByCategoriaAsc(String mesReferencia);
    Optional<OrcamentoMensal> findByMesReferenciaAndCategoriaIgnoreCase(String mesReferencia, String categoria);
}
