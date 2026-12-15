package com.meudinheiro.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * CLASSE/OBJETO de domínio: representa uma conexão bancária (simulada).
 * ENCAPSULAMENTO: estado interno controlado por métodos (conectar/sincronizar/desconectar).
 */
@Entity
@Table(name = "contas_bancarias")
public class ContaBancaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do banco é obrigatório")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String banco;

    @NotBlank(message = "O nome do titular é obrigatório")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String titular;

    @Size(max = 30)
    @Column(name = "numero_conta", length = 30)
    private String numeroConta;

    @Column(nullable = false)
    private boolean conectada;

    @Size(max = 40)
    @Column(nullable = false, length = 40)
    private String status;

    @Column(name = "ultima_sincronizacao")
    private LocalDateTime ultimaSincronizacao;

    public ContaBancaria() {
    }

    public ContaBancaria(String banco, String titular, String numeroConta) {
        this.banco = banco;
        this.titular = titular;
        this.numeroConta = numeroConta;
        this.conectada = false;
        this.status = "DESCONECTADA";
    }

    // Regras de negócio encapsuladas (controlam o estado do objeto).
    public void conectar() {
        this.conectada = true;
        this.status = "CONECTADA";
        this.ultimaSincronizacao = LocalDateTime.now();
    }

    public void sincronizar() {
        if (!conectada) {
            throw new IllegalStateException("Não é possível sincronizar uma conta desconectada.");
        }
        this.status = "SINCRONIZADA";
        this.ultimaSincronizacao = LocalDateTime.now();
    }

    public void desconectar() {
        this.conectada = false;
        this.status = "DESCONECTADA";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBanco() {
        return banco;
    }

    public void setBanco(String banco) {
        this.banco = banco;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getNumeroConta() {
        return numeroConta;
    }

    public void setNumeroConta(String numeroConta) {
        this.numeroConta = numeroConta;
    }

    public boolean isConectada() {
        return conectada;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getUltimaSincronizacao() {
        return ultimaSincronizacao;
    }
}
