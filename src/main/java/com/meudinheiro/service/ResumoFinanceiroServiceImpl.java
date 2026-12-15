package com.meudinheiro.service;

import com.meudinheiro.domain.MovimentacaoFinanceira;
import com.meudinheiro.domain.Receita;
import com.meudinheiro.domain.Despesa;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * Implementação concreta do contrato ResumoFinanceiroService.
 * Demonstra ABSTRAÇÃO (implementa interface) e POLIMORFISMO no uso:
 * o cálculo do saldo percorre a lista como MovimentacaoFinanceira e chama
 * impactoNoSaldo(), que se comporta diferente em Receita e Despesa.
 */
@Component
public class ResumoFinanceiroServiceImpl implements ResumoFinanceiroService {

    @Override
    public BigDecimal calcularTotalReceitas(List<? extends MovimentacaoFinanceira> movimentacoes) {
        return movimentacoes.stream()
                .filter(m -> m instanceof Receita)
                .map(MovimentacaoFinanceira::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal calcularTotalDespesas(List<? extends MovimentacaoFinanceira> movimentacoes) {
        return movimentacoes.stream()
                .filter(m -> m instanceof Despesa)
                .map(MovimentacaoFinanceira::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal calcularSaldo(List<? extends MovimentacaoFinanceira> movimentacoes) {
        // POLIMORFISMO em ação: cada objeto responde de forma diferente ao mesmo método.
        return movimentacoes.stream()
                .map(MovimentacaoFinanceira::impactoNoSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public YearMonth mesAtual() {
        return YearMonth.now();
    }
}
