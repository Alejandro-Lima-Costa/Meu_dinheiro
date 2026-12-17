package com.meudinheiro.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * ENTIDADE usada no MODO DEMO: "caixa de entrada" local para visualizar
 * os e-mails de verificação/recuperação quando não há SMTP configurado.
 */
@Entity
@Table(name = "emails_demo")
public class EmailDemo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String destinatario;

    @Column(nullable = false, length = 200)
    private String assunto;

    @Column(nullable = false, length = 2000)
    private String mensagem;

    @Column(nullable = false)
    private LocalDateTime enviadoEm;

    public EmailDemo() {
        // JPA
    }

    public EmailDemo(String destinatario, String assunto, String mensagem) {
        this.destinatario = destinatario;
        this.assunto = assunto;
        this.mensagem = mensagem;
        this.enviadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDestinatario() { return destinatario; }
    public void setDestinatario(String destinatario) { this.destinatario = destinatario; }
    public String getAssunto() { return assunto; }
    public void setAssunto(String assunto) { this.assunto = assunto; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    public LocalDateTime getEnviadoEm() { return enviadoEm; }
    public void setEnviadoEm(LocalDateTime enviadoEm) { this.enviadoEm = enviadoEm; }
}
