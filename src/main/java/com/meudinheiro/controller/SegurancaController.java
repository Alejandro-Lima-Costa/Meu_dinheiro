package com.meudinheiro.controller;

import com.meudinheiro.service.SegurancaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seguranca")
public class SegurancaController {

    private final SegurancaService segurancaService;

    public SegurancaController(SegurancaService segurancaService) {
        this.segurancaService = segurancaService;
    }

    @GetMapping
    public String tela(Model model) {
        model.addAttribute("config", segurancaService.obterConfiguracao());
        return "seguranca";
    }

    @PostMapping("/bloqueio")
    public String alternarBloqueio(RedirectAttributes ra) {
        var config = segurancaService.alternarBloqueio();
        ra.addFlashAttribute("sucesso", config.isBloqueado() ? "Aplicação bloqueada." : "Aplicação desbloqueada.");
        return "redirect:/seguranca";
    }

    @PostMapping
    public String atualizar(@RequestParam(defaultValue = "false") boolean protecaoSenha,
                            @RequestParam(defaultValue = "false") boolean alertaGastos,
                            @RequestParam(required = false) String pin,
                            RedirectAttributes ra) {
        try {
            segurancaService.atualizar(protecaoSenha, alertaGastos, pin);
            ra.addFlashAttribute("sucesso", "Configurações de segurança atualizadas.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao atualizar: " + e.getMessage());
        }
        return "redirect:/seguranca";
    }
}
