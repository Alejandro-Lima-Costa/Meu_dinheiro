package com.meudinheiro.service;

import com.meudinheiro.domain.*;
import com.meudinheiro.repository.MovimentacaoFinanceiraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * CLASSE de serviço: orquestra regras de transações/movimentações.
 * Demonstra uso de OBJETOS do domínio e POLIMORFISMO ao manipular Receita/Despesa
 * através da abstração MovimentacaoFinanceira.
 */
@Service
public class FinanceiroService {

    private final MovimentacaoFinanceiraRepository movimentacaoRepository;
    private final ResumoFinanceiroService resumoService; // depende da ABSTRAÇÃO (interface)

    public FinanceiroService(MovimentacaoFinanceiraRepository movimentacaoRepository,
                            ResumoFinanceiroService resumoService) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.resumoService = resumoService;
    }

    public List<MovimentacaoFinanceira> listarTodas() {
        return movimentacaoRepository.findAll().stream()
                .sorted((a, b) -> {
                    int cmp = b.getData().compareTo(a.getData());
                    return cmp != 0 ? cmp : Long.compare(b.getId() == null ? 0 : b.getId(), a.getId() == null ? 0 : a.getId());
                })
                .toList();
    }

    public List<MovimentacaoFinanceira> listarPorMes(YearMonth mes) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        return movimentacaoRepository.findByDataBetweenOrderByDataDescIdDesc(inicio, fim);
    }

    public List<MovimentacaoFinanceira> filtrar(YearMonth mes, String categoria, String tipo) {
        List<MovimentacaoFinanceira> base = (mes != null) ? listarPorMes(mes) : listarTodas();
        return base.stream()
                .filter(m -> categoria == null || categoria.isBlank() || m.getCategoria().equalsIgnoreCase(categoria))
                .filter(m -> tipo == null || tipo.isBlank() || m.getTipo().equalsIgnoreCase(tipo))
                .toList();
    }

    @Transactional
    public MovimentacaoFinanceira registrarReceita(String descricao, BigDecimal valor, LocalDate data, String categoria) {
        Receita receita = new Receita(descricao, valor, data, categoria); // OBJETO concreto
        return movimentacaoRepository.save(receita);
    }

    @Transactional
    public MovimentacaoFinanceira registrarDespesa(String descricao, BigDecimal valor, LocalDate data, String categoria) {
        Despesa despesa = new Despesa(descricao, valor, data, categoria); // OBJETO concreto
        return movimentacaoRepository.save(despesa);
    }

    @Transactional
    public MovimentacaoFinanceira registrar(String tipo, String descricao, BigDecimal valor, LocalDate data, String categoria) {
        // Polimorfismo de criação: decide a subclasse com base no tipo.
        if ("RECEITA".equalsIgnoreCase(tipo)) {
            return registrarReceita(descricao, valor, data, categoria);
        } else if ("DESPESA".equalsIgnoreCase(tipo)) {
            return registrarDespesa(descricao, valor, data, categoria);
        }
        throw new IllegalArgumentException("Tipo de movimentação inválido: " + tipo);
    }

    @Transactional
    public void remover(Long id) {
        if (!movimentacaoRepository.existsById(id)) {
            throw new IllegalArgumentException("Transação não encontrada: " + id);
        }
        movimentacaoRepository.deleteById(id);
    }

    public BigDecimal totalReceitasMes(YearMonth mes) {
        return resumoService.calcularTotalReceitas(listarPorMes(mes));
    }

    public BigDecimal totalDespesasMes(YearMonth mes) {
        return resumoService.calcularTotalDespesas(listarPorMes(mes));
    }

    public BigDecimal saldoMes(YearMonth mes) {
        return resumoService.calcularSaldo(listarPorMes(mes));
    }

    public BigDecimal saldoGeral() {
        return resumoService.calcularSaldo(listarTodas());
    }

    public List<String> listarCategorias() {
        return listarTodas().stream()
                .map(MovimentacaoFinanceira::getCategoria)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
