package com.meudinheiro.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

/**
 * CLASSE/OBJETO de domínio: representa o orçamento mensal (limite/meta de gastos).
 * ENCAPSULAMENTO: atributos privados e regras de negócio dentro da classe.
 */
@Entity
@Table(name = "orcamentos")
public class OrcamentoMensal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O mês de referência é obrigatório")
    @Column(name = "mes_referencia", nullable = false, length = 7)
    private String mesReferencia; // formato YYYY-MM

    @NotBlank(message = "A categoria é obrigatória")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String categoria;

    @NotNull(message = "O limite é obrigatório")
    @DecimalMin(value = "0.01", message = "O limite deve ser maior que zero")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal limite;

    public OrcamentoMensal() {
    }

    public OrcamentoMensal(YearMonth mesReferencia, String categoria, BigDecimal limite) {
        this.mesReferencia = mesReferencia.toString();
        this.categoria = categoria;
        setLimite(limite);
    }

    // Regra de negócio encapsulada: calcula percentual utilizado do orçamento.
    public BigDecimal calcularPercentualUtilizado(BigDecimal totalGasto) {
        if (limite == null || limite.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal gasto = totalGasto == null ? BigDecimal.ZERO : totalGasto;
        return gasto.multiply(BigDecimal.valueOf(100))
                .divide(limite, 2, RoundingMode.HALF_UP);
    }

    // Regra de negócio encapsulada: saldo restante do orçamento.
    public BigDecimal calcularSaldoRestante(BigDecimal totalGasto) {
        BigDecimal gasto = totalGasto == null ? BigDecimal.ZERO : totalGasto;
        return limite.subtract(gasto);
    }

    public boolean estourado(BigDecimal totalGasto) {
        return calcularSaldoRestante(totalGasto).compareTo(BigDecimal.ZERO) < 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMesReferencia() {
        return mesReferencia;
    }

    public YearMonth getMesReferenciaAsYearMonth() {
        return mesReferencia == null ? null : YearMonth.parse(mesReferencia);
    }

    public void setMesReferencia(String mesReferencia) {
        this.mesReferencia = mesReferencia;
    }

    public void setMesReferencia(YearMonth mesReferencia) {
        this.mesReferencia = mesReferencia == null ? null : mesReferencia.toString();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getLimite() {
        return limite;
    }

    public void setLimite(BigDecimal limite) {
        if (limite == null || limite.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O limite do orçamento deve ser maior que zero.");
        }
        this.limite = limite;
    }
}
