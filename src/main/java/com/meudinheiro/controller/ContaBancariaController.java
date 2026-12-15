package com.meudinheiro.controller;

import com.meudinheiro.service.ContaBancariaService;
import com.meudinheiro.service.SegurancaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contas")
public class ContaBancariaController {

    private final ContaBancariaService contaService;
    private final SegurancaService segurancaService;

    public ContaBancariaController(ContaBancariaService contaService, SegurancaService segurancaService) {
        this.contaService = contaService;
        this.segurancaService = segurancaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("contas", contaService.listarTodas());
        model.addAttribute("bloqueado", segurancaService.isBloqueado());
        return "contas";
    }

    @PostMapping
    public String criar(@RequestParam String banco,
                        @RequestParam String titular,
                        @RequestParam(required = false) String numeroConta,
                        RedirectAttributes ra) {
        try {
            contaService.salvar(banco, titular, numeroConta);
            ra.addFlashAttribute("sucesso", "Conta bancária cadastrada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao cadastrar conta: " + e.getMessage());
        }
        return "redirect:/contas";
    }

    @PostMapping("/{id}/conectar")
    public String conectar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            contaService.conectar(id);
            ra.addFlashAttribute("sucesso", "Conta conectada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/contas";
    }

    @PostMapping("/{id}/sincronizar")
    public String sincronizar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            contaService.sincronizar(id);
            ra.addFlashAttribute("sucesso", "Conta sincronizada com sucesso (simulação).");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/contas";
    }

    @PostMapping("/{id}/desconectar")
    public String desconectar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            contaService.desconectar(id);
            ra.addFlashAttribute("sucesso", "Conta desconectada.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/contas";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            contaService.remover(id);
            ra.addFlashAttribute("sucesso", "Conta removida.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/contas";
    }
}
