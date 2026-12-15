package com.meudinheiro.domain;

import java.math.BigDecimal;

/**
 * ABSTRAÇÃO (interface): define o contrato de comportamento financeiro.
 * Qualquer movimentação que impacte o saldo deve implementar este contrato.
 * Isso demonstra baixo acoplamento: serviços dependem da abstração, não da classe concreta.
 */
public interface ImpactoFinanceiro {

    /**
     * Retorna o impacto da movimentação no saldo.
     * Receitas retornam valor positivo; despesas retornam valor negativo (POLIMORFISMO).
     */
    BigDecimal impactoNoSaldo();

    /**
     * Retorna o tipo da movimentação (ex.: "RECEITA" ou "DESPESA").
     */
    String getTipo();
}
