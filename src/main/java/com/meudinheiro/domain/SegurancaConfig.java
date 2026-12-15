package com.meudinheiro.domain;

import jakarta.persistence.*;

/**
 * CLASSE/OBJETO de domínio: configurações de segurança/bloqueio da aplicação.
 * ENCAPSULAMENTO: o estado "bloqueado" é alterado apenas por métodos de intenção.
 */
@Entity
@Table(name = "seguranca_config")
public class SegurancaConfig {

    @Id
    private Long id;

    @Column(nullable = false)
    private boolean bloqueado;

    @Column(name = "protecao_senha", nullable = false)
    private boolean protecaoSenha;

    @Column(name = "alerta_gastos", nullable = false)
    private boolean alertaGastos;

    @Column(name = "pin", length = 20)
    private String pin;

    public SegurancaConfig() {
    }

    public SegurancaConfig(Long id, boolean bloqueado, boolean protecaoSenha, boolean alertaGastos, String pin) {
        this.id = id;
        this.bloqueado = bloqueado;
        this.protecaoSenha = protecaoSenha;
        this.alertaGastos = alertaGastos;
        this.pin = pin;
    }

    public void bloquear() {
        this.bloqueado = true;
    }

    public void desbloquear() {
        this.bloqueado = false;
    }

    public void alternarBloqueio() {
        this.bloqueado = !this.bloqueado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public boolean isProtecaoSenha() {
        return protecaoSenha;
    }

    public void setProtecaoSenha(boolean protecaoSenha) {
        this.protecaoSenha = protecaoSenha;
    }

    public boolean isAlertaGastos() {
        return alertaGastos;
    }

    public void setAlertaGastos(boolean alertaGastos) {
        this.alertaGastos = alertaGastos;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }
}
