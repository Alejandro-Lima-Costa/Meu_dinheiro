package com.meudinheiro.service;

import com.meudinheiro.domain.Despesa;
import com.meudinheiro.domain.MovimentacaoFinanceira;
import com.meudinheiro.domain.OrcamentoMensal;
import com.meudinheiro.repository.OrcamentoMensalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço de orçamento mensal. Usa objetos de domínio (OrcamentoMensal) que
 * encapsulam as regras de cálculo de percentual/saldo restante.
 */
@Service
public class OrcamentoService {

    private final OrcamentoMensalRepository orcamentoRepository;
    private final FinanceiroService financeiroService;

    public OrcamentoService(OrcamentoMensalRepository orcamentoRepository, FinanceiroService financeiroService) {
        this.orcamentoRepository = orcamentoRepository;
        this.financeiroService = financeiroService;
    }

    public List<OrcamentoMensal> listarPorMes(YearMonth mes) {
        return orcamentoRepository.findByMesReferenciaOrderByCategoriaAsc(mes.toString());
    }

    public List<OrcamentoMensal> listarTodos() {
        return orcamentoRepository.findAll();
    }

    @Transactional
    public OrcamentoMensal salvar(YearMonth mes, String categoria, BigDecimal limite) {
        OrcamentoMensal orcamento = orcamentoRepository
                .findByMesReferenciaAndCategoriaIgnoreCase(mes.toString(), categoria)
                .orElse(new OrcamentoMensal(mes, categoria, limite));
        orcamento.setMesReferencia(mes);
        orcamento.setCategoria(categoria);
        orcamento.setLimite(limite); // validação encapsulada
        return orcamentoRepository.save(orcamento);
    }

    @Transactional
    public void remover(Long id) {
        orcamentoRepository.deleteById(id);
    }

    public BigDecimal totalGastoCategoriaNoMes(String categoria, YearMonth mes) {
        List<MovimentacaoFinanceira> movimentacoes = financeiroService.listarPorMes(mes);
        return movimentacoes.stream()
                .filter(m -> m instanceof Despesa)
                .filter(m -> m.getCategoria().equalsIgnoreCase(categoria))
                .map(MovimentacaoFinanceira::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Monta uma visão consolidada do orçamento para exibição na tela.
     */
    public List<StatusOrcamento> statusDoMes(YearMonth mes) {
        List<OrcamentoMensal> orcamentos = listarPorMes(mes);
        List<StatusOrcamento> resultado = new ArrayList<>();
        for (OrcamentoMensal o : orcamentos) {
            BigDecimal gasto = totalGastoCategoriaNoMes(o.getCategoria(), mes);
            resultado.add(new StatusOrcamento(
                    o,
                    gasto,
                    o.calcularPercentualUtilizado(gasto),
                    o.calcularSaldoRestante(gasto),
                    o.estourado(gasto)
            ));
        }
        return resultado;
    }

    /** DTO simples para a view (objeto de apoio). */
    public record StatusOrcamento(
            OrcamentoMensal orcamento,
            BigDecimal totalGasto,
            BigDecimal percentualUtilizado,
            BigDecimal saldoRestante,
            boolean estourado
    ) { }
}
