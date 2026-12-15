package com.meudinheiro.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * ABSTRAÇÃO (interface): contrato para cálculo de resumo financeiro.
 * Permite trocar a estratégia de cálculo sem alterar quem consome o serviço.
 */
public interface ResumoFinanceiroService {

    BigDecimal calcularTotalReceitas(List<? extends com.meudinheiro.domain.MovimentacaoFinanceira> movimentacoes);

    BigDecimal calcularTotalDespesas(List<? extends com.meudinheiro.domain.MovimentacaoFinanceira> movimentacoes);

    BigDecimal calcularSaldo(List<? extends com.meudinheiro.domain.MovimentacaoFinanceira> movimentacoes);

    YearMonth mesAtual();
}
