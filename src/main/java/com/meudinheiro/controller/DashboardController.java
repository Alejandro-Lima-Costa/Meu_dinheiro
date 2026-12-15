package com.meudinheiro.controller;

import com.meudinheiro.domain.MovimentacaoFinanceira;
import com.meudinheiro.service.*;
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
public class DashboardController {

    private final FinanceiroService financeiroService;
    private final OrcamentoService orcamentoService;
    private final SegurancaService segurancaService;
    private final ContaBancariaService contaBancariaService;

    public DashboardController(FinanceiroService financeiroService,
                               OrcamentoService orcamentoService,
                               SegurancaService segurancaService,
                               ContaBancariaService contaBancariaService) {
        this.financeiroService = financeiroService;
        this.orcamentoService = orcamentoService;
        this.segurancaService = segurancaService;
        this.contaBancariaService = contaBancariaService;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) String mes, Model model) {
        YearMonth mesRef = (mes == null || mes.isBlank()) ? YearMonth.now() : YearMonth.parse(mes);
        List<MovimentacaoFinanceira> movimentacoes = financeiroService.listarPorMes(mesRef);

        model.addAttribute("mesSelecionado", mesRef.toString());
        model.addAttribute("mesLabel", formatarMes(mesRef));
        model.addAttribute("movimentacoes", movimentacoes);
        model.addAttribute("totalReceitas", financeiroService.totalReceitasMes(mesRef));
        model.addAttribute("totalDespesas", financeiroService.totalDespesasMes(mesRef));
        model.addAttribute("saldoMes", financeiroService.saldoMes(mesRef));
        model.addAttribute("saldoGeral", financeiroService.saldoGeral());
        model.addAttribute("orcamentos", orcamentoService.statusDoMes(mesRef));
        model.addAttribute("seguranca", segurancaService.obterConfiguracao());
        model.addAttribute("contas", contaBancariaService.listarTodas());
        model.addAttribute("categorias", financeiroService.listarCategorias());
        return "index";
    }

    private String formatarMes(YearMonth mes) {
        String[] meses = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        return meses[mes.getMonthValue() - 1] + " / " + mes.getYear();
    }
}
