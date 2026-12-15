package com.meudinheiro.controller;

import com.meudinheiro.domain.MovimentacaoFinanceira;
import com.meudinheiro.service.FinanceiroService;
import com.meudinheiro.service.SegurancaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Controller
@RequestMapping("/transacoes")
public class TransacaoController {

    private final FinanceiroService financeiroService;
    private final SegurancaService segurancaService;

    public TransacaoController(FinanceiroService financeiroService, SegurancaService segurancaService) {
        this.financeiroService = financeiroService;
        this.segurancaService = segurancaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String mes,
                         @RequestParam(required = false) String categoria,
                         @RequestParam(required = false) String tipo,
                         Model model) {
        YearMonth mesRef = (mes == null || mes.isBlank()) ? null : YearMonth.parse(mes);
        List<MovimentacaoFinanceira> movimentacoes = financeiroService.filtrar(mesRef, categoria, tipo);

        model.addAttribute("movimentacoes", movimentacoes);
        model.addAttribute("mesSelecionado", mes == null ? "" : mes);
        model.addAttribute("categoriaSelecionada", categoria == null ? "" : categoria);
        model.addAttribute("tipoSelecionado", tipo == null ? "" : tipo);
        model.addAttribute("categorias", financeiroService.listarCategorias());
        model.addAttribute("bloqueado", segurancaService.isBloqueado());
        return "transacoes";
    }

    @PostMapping
    public String criar(@RequestParam String tipo,
                        @RequestParam String descricao,
                        @RequestParam BigDecimal valor,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                        @RequestParam String categoria,
                        RedirectAttributes ra) {
        if (segurancaService.isBloqueado()) {
            ra.addFlashAttribute("erro", "Aplicação bloqueada. Desbloqueie na tela de Segurança para cadastrar transações.");
            return "redirect:/transacoes";
        }
        try {
            financeiroService.registrar(tipo, descricao, valor, data, categoria);
            ra.addFlashAttribute("sucesso", "Transação cadastrada com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao cadastrar: " + e.getMessage());
        }
        return "redirect:/transacoes";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        if (segurancaService.isBloqueado()) {
            ra.addFlashAttribute("erro", "Aplicação bloqueada. Desbloqueie para remover transações.");
            return "redirect:/transacoes";
        }
        try {
            financeiroService.remover(id);
            ra.addFlashAttribute("sucesso", "Transação removida.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao remover: " + e.getMessage());
        }
        return "redirect:/transacoes";
    }
}
