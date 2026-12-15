package com.meudinheiro.controller;

import com.meudinheiro.service.OrcamentoService;
import com.meudinheiro.service.SegurancaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.YearMonth;

@Controller
@RequestMapping("/orcamentos")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;
    private final SegurancaService segurancaService;

    public OrcamentoController(OrcamentoService orcamentoService, SegurancaService segurancaService) {
        this.orcamentoService = orcamentoService;
        this.segurancaService = segurancaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String mes, Model model) {
        YearMonth mesRef = (mes == null || mes.isBlank()) ? YearMonth.now() : YearMonth.parse(mes);
        model.addAttribute("mesSelecionado", mesRef.toString());
        model.addAttribute("orcamentos", orcamentoService.statusDoMes(mesRef));
        model.addAttribute("bloqueado", segurancaService.isBloqueado());
        return "orcamentos";
    }

    @PostMapping
    public String salvar(@RequestParam String mes,
                         @RequestParam String categoria,
                         @RequestParam BigDecimal limite,
                         RedirectAttributes ra) {
        if (segurancaService.isBloqueado()) {
            ra.addFlashAttribute("erro", "Aplicação bloqueada. Desbloqueie para alterar orçamentos.");
            return "redirect:/orcamentos?mes=" + mes;
        }
        try {
            orcamentoService.salvar(YearMonth.parse(mes), categoria, limite);
            ra.addFlashAttribute("sucesso", "Orçamento salvo com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao salvar orçamento: " + e.getMessage());
        }
        return "redirect:/orcamentos?mes=" + mes;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, @RequestParam String mes, RedirectAttributes ra) {
        if (segurancaService.isBloqueado()) {
            ra.addFlashAttribute("erro", "Aplicação bloqueada. Desbloqueie para remover orçamentos.");
            return "redirect:/orcamentos?mes=" + mes;
        }
        try {
            orcamentoService.remover(id);
            ra.addFlashAttribute("sucesso", "Orçamento removido.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao remover: " + e.getMessage());
        }
        return "redirect:/orcamentos?mes=" + mes;
    }
}
