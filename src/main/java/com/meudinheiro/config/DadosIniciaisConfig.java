package com.meudinheiro.config;

import com.meudinheiro.domain.*;
import com.meudinheiro.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Seed de dados iniciais para a aplicação já abrir populada (útil para o vídeo/demo).
 * Cria objetos das classes de domínio, demonstrando instanciação de OBJETOS.
 */
@Configuration
public class DadosIniciaisConfig {

    @Bean
    CommandLineRunner carregarDados(MovimentacaoFinanceiraRepository movimentacaoRepository,
                                    OrcamentoMensalRepository orcamentoRepository,
                                    ContaBancariaRepository contaRepository,
                                    SegurancaConfigRepository segurancaRepository) {
        return args -> {
            if (movimentacaoRepository.count() > 0) {
                return; // já populado (ex.: banco em arquivo)
            }

            YearMonth mesAtual = YearMonth.now();
            YearMonth mesAnterior = mesAtual.minusMonths(1);

            // RECEITAS (objetos da subclasse Receita)
            movimentacaoRepository.save(new Receita("Salário", new BigDecimal("5500.00"),
                    mesAtual.atDay(5), "Salário"));
            movimentacaoRepository.save(new Receita("Freelance site", new BigDecimal("1200.00"),
                    mesAtual.atDay(10), "Renda Extra"));
            movimentacaoRepository.save(new Receita("Reembolso", new BigDecimal("250.00"),
                    mesAtual.atDay(12), "Outros"));

            // DESPESAS (objetos da subclasse Despesa)
            movimentacaoRepository.save(new Despesa("Aluguel", new BigDecimal("1800.00"),
                    mesAtual.atDay(2), "Moradia"));
            movimentacaoRepository.save(new Despesa("Supermercado", new BigDecimal("850.00"),
                    mesAtual.atDay(8), "Alimentação"));
            movimentacaoRepository.save(new Despesa("Conta de luz", new BigDecimal("220.00"),
                    mesAtual.atDay(9), "Moradia"));
            movimentacaoRepository.save(new Despesa("Internet", new BigDecimal("120.00"),
                    mesAtual.atDay(6), "Moradia"));
            movimentacaoRepository.save(new Despesa("Academia", new BigDecimal("99.90"),
                    mesAtual.atDay(3), "Saúde"));
            movimentacaoRepository.save(new Despesa("Transporte (Uber/Ônibus)", new BigDecimal("260.00"),
                    mesAtual.atDay(11), "Transporte"));
            movimentacaoRepository.save(new Despesa("Streaming", new BigDecimal("55.90"),
                    mesAtual.atDay(4), "Lazer"));

            // Algumas do mês anterior (para filtros)
            movimentacaoRepository.save(new Receita("Salário (mês anterior)", new BigDecimal("5200.00"),
                    mesAnterior.atDay(5), "Salário"));
            movimentacaoRepository.save(new Despesa("Aluguel (mês anterior)", new BigDecimal("1800.00"),
                    mesAnterior.atDay(2), "Moradia"));

            // ORÇAMENTOS (objetos de OrcamentoMensal)
            orcamentoRepository.save(new OrcamentoMensal(mesAtual, "Moradia", new BigDecimal("2200.00")));
            orcamentoRepository.save(new OrcamentoMensal(mesAtual, "Alimentação", new BigDecimal("1000.00")));
            orcamentoRepository.save(new OrcamentoMensal(mesAtual, "Transporte", new BigDecimal("400.00")));
            orcamentoRepository.save(new OrcamentoMensal(mesAtual, "Lazer", new BigDecimal("200.00")));
            orcamentoRepository.save(new OrcamentoMensal(mesAtual, "Saúde", new BigDecimal("300.00")));

            // CONTA BANCÁRIA (objeto ContaBancaria)
            ContaBancaria conta = new ContaBancaria("Banco Demo", "Usuário Exemplo", "0001-9 / 12345-6");
            conta.conectar();
            conta.sincronizar();
            contaRepository.save(conta);

            ContaBancaria conta2 = new ContaBancaria("Banco Secundário", "Usuário Exemplo", "0002-1 / 98765-4");
            contaRepository.save(conta2); // fica desconectada (para demonstrar estados)

            // SEGURANÇA (objeto SegurancaConfig)
            segurancaRepository.save(new SegurancaConfig(1L, false, true, true, "1234"));
        };
    }
}
