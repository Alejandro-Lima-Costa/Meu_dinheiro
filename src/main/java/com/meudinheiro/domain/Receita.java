package com.meudinheiro.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * HERANÇA: Receita é uma especialização de MovimentacaoFinanceira.
 * POLIMORFISMO: sobrescreve impactoNoSaldo() retornando valor POSITIVO.
 */
@Entity
@DiscriminatorValue("RECEITA")
public class Receita extends MovimentacaoFinanceira {

    public Receita() {
        super();
    }

    public Receita(String descricao, BigDecimal valor, LocalDate data, String categoria) {
        super(descricao, valor, data, categoria);
    }

    @Override
    public BigDecimal impactoNoSaldo() {
        // Receita soma ao saldo (positivo)
        return getValor();
    }

    @Override
    public String getTipo() {
        return "RECEITA";
    }

    @Override
    public String getDescricaoDetalhada() {
        return "[+] " + super.getDescricaoDetalhada();
    }
}
