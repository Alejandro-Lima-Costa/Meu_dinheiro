package com.meudinheiro.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * ENTIDADE DE AUTENTICAÇÃO (POO/encapsulamento):
 * representa o usuário do sistema. A senha é armazenada apenas como hash BCrypt.
 * As regras de verificação de e-mail e bloqueio/tentativas ficam dentro da classe.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome completo")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "Informe o e-mail")
    @Email(message = "E-mail inválido")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @NotBlank(message = "Informe a senha")
    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(name = "email_verificado", nullable = false)
    private boolean emailVerificado;

    @Column(name = "codigo_verificacao", length = 6)
    private String codigoVerificacao;

    @Column(name = "codigo_expira_em")
    private LocalDateTime codigoExpiraEm;

    @Column(name = "tentativas_verificacao", nullable = false)
    private int tentativasVerificacao;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    public Usuario() {
        // JPA
    }

    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email == null ? null : email.trim().toLowerCase();
        this.senhaHash = senhaHash;
        this.emailVerificado = false;
        this.ativo = true;
        this.criadoEm = LocalDateTime.now();
    }

    /** Regra encapsulada: gera novo código de verificação de 6 dígitos com validade. */
    public String gerarCodigoVerificacao(int minutosValidade, java.security.SecureRandom random) {
        int numero = 100000 + random.nextInt(900000);
        this.codigoVerificacao = String.valueOf(numero);
        this.codigoExpiraEm = LocalDateTime.now().plusMinutes(minutosValidade);
        this.tentativasVerificacao = 0;
        return this.codigoVerificacao;
    }

    /** Regra encapsulada: verifica código, tentativas e expiração. */
    public boolean verificarCodigo(String codigo) {
        if (emailVerificado || codigoVerificacao == null || codigoExpiraEm == null) {
            return false;
        }
        if (LocalDateTime.now().isAfter(codigoExpiraEm)) {
            return false;
        }
        if (tentativasVerificacao >= 5) {
            return false;
        }
        tentativasVerificacao++;
        if (codigoVerificacao.equals(codigo)) {
            emailVerificado = true;
            codigoVerificacao = null;
            codigoExpiraEm = null;
            return true;
        }
        return false;
    }

    public boolean isCodigoExpirado() {
        return codigoExpiraEm != null && LocalDateTime.now().isAfter(codigoExpiraEm);
    }

    public boolean isCodigoBloqueadoPorTentativas() {
        return tentativasVerificacao >= 5;
    }

    public boolean podeAcessarSistema() {
        return ativo && emailVerificado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public boolean isEmailVerificado() { return emailVerificado; }
    public void setEmailVerificado(boolean emailVerificado) { this.emailVerificado = emailVerificado; }

    public String getCodigoVerificacao() { return codigoVerificacao; }
    public void setCodigoVerificacao(String codigoVerificacao) { this.codigoVerificacao = codigoVerificacao; }

    public LocalDateTime getCodigoExpiraEm() { return codigoExpiraEm; }
    public void setCodigoExpiraEm(LocalDateTime codigoExpiraEm) { this.codigoExpiraEm = codigoExpiraEm; }

    public int getTentativasVerificacao() { return tentativasVerificacao; }
    public void setTentativasVerificacao(int tentativasVerificacao) { this.tentativasVerificacao = tentativasVerificacao; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
