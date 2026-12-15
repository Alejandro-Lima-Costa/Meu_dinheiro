package com.meudinheiro.repository;

import com.meudinheiro.domain.MovimentacaoFinanceira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MovimentacaoFinanceiraRepository extends JpaRepository<MovimentacaoFinanceira, Long> {

    List<MovimentacaoFinanceira> findByDataBetweenOrderByDataDescIdDesc(LocalDate inicio, LocalDate fim);

    List<MovimentacaoFinanceira> findByCategoriaIgnoreCaseOrderByDataDesc(String categoria);

    @Query("SELECT m FROM MovimentacaoFinanceira m WHERE m.data BETWEEN :inicio AND :fim AND LOWER(m.categoria) = LOWER(:categoria) ORDER BY m.data DESC, m.id DESC")
    List<MovimentacaoFinanceira> filtrar(@Param("inicio") LocalDate inicio,
                                         @Param("fim") LocalDate fim,
                                         @Param("categoria") String categoria);
}
