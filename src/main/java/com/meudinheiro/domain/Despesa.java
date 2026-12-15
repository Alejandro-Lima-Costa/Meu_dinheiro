package com.meudinheiro.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * HERANÇA: Despesa é uma especialização de MovimentacaoFinanceira.
 * POLIMORFISMO: sobrescreve impactoNoSaldo() retornando valor NEGATIVO.
 */
@Entity
@DiscriminatorValue("DESPESA")
public class Despesa extends MovimentacaoFinanceira {

    public Despesa() {
        super();
    }

    public Despesa(String descricao, BigDecimal valor, LocalDate data, String categoria) {
        super(descricao, valor, data, categoria);
    }

    @Override
    public BigDecimal impactoNoSaldo() {
        // Despesa subtrai do saldo (negativo) - comportamento polimórfico diferente da Receita
        return getValor().negate();
    }

    @Override
    public String getTipo() {
        return "DESPESA";
    }

    @Override
    public String getDescricaoDetalhada() {
        return "[-] " + super.getDescricaoDetalhada();
    }
}
