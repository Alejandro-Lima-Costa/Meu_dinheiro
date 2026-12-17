package com.meudinheiro.service;

import com.meudinheiro.domain.EmailDemo;
import com.meudinheiro.repository.EmailDemoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serviço de e-mail com duas estratégias (abstração/POO):
 * - SMTP real, quando MAIL_HOST está configurado;
 * - MODO DEMO (caixa local no banco + console), quando não há SMTP.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final EmailDemoRepository emailDemoRepository;

    @Value("${app.mail.from:meudinheiro@local}")
    private String remetente;

    @Value("${app.mail.smtp-enabled:false}")
    private boolean smtpEnabled;

    public EmailService(JavaMailSender mailSender, EmailDemoRepository emailDemoRepository) {
        this.mailSender = mailSender;
        this.emailDemoRepository = emailDemoRepository;
    }

    public void enviar(String destinatario, String assunto, String mensagem) {
        if (smtpEnabled) {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(remetente);
            msg.setTo(destinatario);
            msg.setSubject(assunto);
            msg.setText(mensagem);
            mailSender.send(msg);
            log.info("E-mail enviado por SMTP para {}", destinatario);
        } else {
            emailDemoRepository.save(new EmailDemo(destinatario, assunto, mensagem));
            log.info("[MODO DEMO] E-mail para {}: {} | {}", destinatario, assunto, mensagem);
        }
    }

    public boolean isModoDemo() {
        return !smtpEnabled;
    }

    public List<EmailDemo> caixaDeEntradaDemo(String destinatario) {
        return emailDemoRepository.findTop20ByDestinatarioIgnoreCaseOrderByEnviadoEmDesc(destinatario);
    }
}
