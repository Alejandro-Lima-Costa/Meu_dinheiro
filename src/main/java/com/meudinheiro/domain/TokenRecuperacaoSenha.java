package com.meudinheiro.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * ENTIDADE: token/código de recuperação de senha (hash do token; nunca texto puro).
 */
@Entity
@Table(name = "tokens_recuperacao_senha")
public class TokenRecuperacaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "token_hash", nullable = false, length = 100)
    private String tokenHash;

    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    @Column(name = "usado", nullable = false)
    private boolean usado;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    public TokenRecuperacaoSenha() {
        // JPA
    }

    public TokenRecuperacaoSenha(Usuario usuario, String tokenHash, int minutosValidade) {
        this.usuario = usuario;
        this.tokenHash = tokenHash;
        this.expiraEm = LocalDateTime.now().plusMinutes(minutosValidade);
        this.usado = false;
        this.criadoEm = LocalDateTime.now();
    }

    public boolean isValid(String tokenHashInformado) {
        return !usado
                && this.tokenHash.equals(tokenHashInformado)
                && LocalDateTime.now().isBefore(expiraEm);
    }

    public void marcarComoUsado() {
        this.usado = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
    public LocalDateTime getExpiraEm() { return expiraEm; }
    public void setExpiraEm(LocalDateTime expiraEm) { this.expiraEm = expiraEm; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
