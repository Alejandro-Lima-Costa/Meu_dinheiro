package com.meudinheiro.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * ABSTRAÇÃO + HERANÇA: classe base abstrata para movimentações financeiras.
 * Concentra atributos e comportamentos comuns (ENCAPSULAMENTO) e define
 * métodos abstratos/polimórficos que as subclasses devem especializar.
 *
 * Estratégia JPA SINGLE_TABLE: Receita e Despesa ficam na mesma tabela "movimentacoes",
 * diferenciadas pela coluna "tipo_movimentacao" (discriminator).
 */
@Entity
@Table(name = "movimentacoes")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_movimentacao", discriminatorType = DiscriminatorType.STRING)
public abstract class MovimentacaoFinanceira implements ImpactoFinanceiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 120, message = "A descrição deve ter no máximo 120 caracteres")
    @Column(nullable = false, length = 120)
    private String descricao;

    @NotNull(message = "O valor é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "Valor inválido")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @NotNull(message = "A data é obrigatória")
    @Column(nullable = false)
    private LocalDate data;

    @NotBlank(message = "A categoria é obrigatória")
    @Size(max = 60, message = "A categoria deve ter no máximo 60 caracteres")
    @Column(nullable = false, length = 60)
    private String categoria;

    protected MovimentacaoFinanceira() {
        // Construtor protegido exigido pelo JPA
    }

    protected MovimentacaoFinanceira(String descricao, BigDecimal valor, LocalDate data, String categoria) {
        this.descricao = descricao;
        setValor(valor); // usa setter para aplicar validação (ENCAPSULAMENTO)
        this.data = data;
        this.categoria = categoria;
    }

    // POLIMORFISMO: cada subclasse define como impacta o saldo.
    @Override
    public abstract BigDecimal impactoNoSaldo();

    // POLIMORFISMO: cada subclasse informa seu tipo.
    @Override
    public abstract String getTipo();

    // Método polimórfico utilitário: rótulo para exibição (sobrescrito quando necessário).
    public String getDescricaoDetalhada() {
        return getTipo() + " - " + descricao + " (" + categoria + ")";
    }

    // ENCAPSULAMENTO: getters e setters com regras de validação.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da movimentação deve ser maior que zero.");
        }
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MovimentacaoFinanceira that = (MovimentacaoFinanceira) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
