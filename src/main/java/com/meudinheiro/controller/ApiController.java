package com.meudinheiro.controller;

import com.meudinheiro.domain.MovimentacaoFinanceira;
import com.meudinheiro.service.FinanceiroService;
import com.meudinheiro.service.OrcamentoService;
import com.meudinheiro.service.ResumoFinanceiroService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API REST simples (além da interface web com Thymeleaf).
 * Útil para demonstrar a camada controller/REST do Spring.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final FinanceiroService financeiroService;
    private final OrcamentoService orcamentoService;
    private final ResumoFinanceiroService resumoFinanceiroService;

    public ApiController(FinanceiroService financeiroService,
                         OrcamentoService orcamentoService,
                         ResumoFinanceiroService resumoFinanceiroService) {
        this.financeiroService = financeiroService;
        this.orcamentoService = orcamentoService;
        this.resumoFinanceiroService = resumoFinanceiroService;
    }

    @GetMapping("/resumo")
    public Map<String, Object> resumo(@RequestParam(required = false) String mes) {
        YearMonth mesRef = (mes == null || mes.isBlank()) ? YearMonth.now() : YearMonth.parse(mes);
        List<MovimentacaoFinanceira> movs = financeiroService.listarPorMes(mesRef);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("mes", mesRef.toString());
        body.put("totalReceitas", resumoFinanceiroService.calcularTotalReceitas(movs));
        body.put("totalDespesas", resumoFinanceiroService.calcularTotalDespesas(movs));
        body.put("saldo", resumoFinanceiroService.calcularSaldo(movs));
        body.put("quantidadeTransacoes", movs.size());
        return body;
    }

    @GetMapping("/transacoes")
    public List<MovimentacaoFinanceira> listar(@RequestParam(required = false) String mes,
                                               @RequestParam(required = false) String categoria,
                                               @RequestParam(required = false) String tipo) {
        YearMonth mesRef = (mes == null || mes.isBlank()) ? null : YearMonth.parse(mes);
        return financeiroService.filtrar(mesRef, categoria, tipo);
    }

    @PostMapping("/transacoes")
    public ResponseEntity<?> criar(@RequestBody TransacaoRequest req) {
        MovimentacaoFinanceira m = financeiroService.registrar(req.tipo(), req.descricao(), req.valor(), req.data(), req.categoria());
        return ResponseEntity.ok(m);
    }

    @DeleteMapping("/transacoes/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        financeiroService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orcamentos")
    public Object orcamentos(@RequestParam(required = false) String mes) {
        YearMonth mesRef = (mes == null || mes.isBlank()) ? YearMonth.now() : YearMonth.parse(mes);
        return orcamentoService.statusDoMes(mesRef);
    }

    public record TransacaoRequest(String tipo, String descricao, BigDecimal valor,
                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                   String categoria) { }
}
