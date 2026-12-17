package com.meudinheiro.controller;

import com.meudinheiro.domain.EmailDemo;
import com.meudinheiro.service.AuthService;
import com.meudinheiro.service.EmailService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.regex.Pattern;

/** Controller das telas públicas de autenticação. */
@Controller
public class AuthController {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    private static final Pattern CODIGO_PATTERN = Pattern.compile("^\\d{6}$");

    private final AuthService authService;
    private final EmailService emailService;

    public AuthController(AuthService authService, EmailService emailService) {
        this.authService = authService;
        this.emailService = emailService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String erro,
                        @RequestParam(required = false) String logout,
                        @RequestParam(required = false) String email,
                        Model model) {
        if (erro != null) {
            model.addAttribute("erro", "E-mail/senha inválidos, conta não verificada ou conta bloqueada.");
        }
        if (logout != null) {
            model.addAttribute("sucesso", "Você saiu da sua conta com segurança.");
        }
        model.addAttribute("email", email == null ? "" : email);
        model.addAttribute("modoDemo", emailService.isModoDemo());
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome,
                            @RequestParam String email,
                            @RequestParam String senha,
                            @RequestParam String confirmacaoSenha,
                            RedirectAttributes ra) {
        try {
            validarCadastro(nome, email, senha, confirmacaoSenha);
            authService.registrar(nome, email, senha);
            ra.addAttribute("email", email.trim().toLowerCase());
            ra.addFlashAttribute("sucesso", "Conta criada! Enviamos um código de verificação para o seu e-mail.");
            return "redirect:/verificar";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
            ra.addFlashAttribute("nome", nome);
            ra.addFlashAttribute("email", email);
            return "redirect:/cadastro";
        }
    }

    @GetMapping("/verificar")
    public String verificar(@RequestParam(required = false) String email, Model model) {
        if (email != null) {
            model.addAttribute("email", email);
        } else if (!model.containsAttribute("email")) {
            model.addAttribute("email", "");
        }
        model.addAttribute("modoDemo", emailService.isModoDemo());
        return "auth/verificar";
    }

    @PostMapping("/verificar")
    public String verificarCodigo(@RequestParam String email,
                                  @RequestParam String codigo,
                                  RedirectAttributes ra) {
        try {
            AuthService.ResultadoVerificacao resultado = authService.verificarEmail(email, codigo);
            if (resultado == AuthService.ResultadoVerificacao.SUCESSO) {
                ra.addFlashAttribute("sucesso", "E-mail verificado! Agora você pode entrar no sistema.");
                return "redirect:/login";
            }
            String mensagem = switch (resultado) {
                case INCORRETO -> "Código incorreto. Tente novamente.";
                case EXPIRADO -> "Código expirado. Solicite um novo código.";
                case BLOQUEADO -> "Número máximo de tentativas excedido. Solicite um novo código.";
                case SUCESSO -> "";
            };
            ra.addFlashAttribute("erro", mensagem);
            ra.addFlashAttribute("email", email);
            return "redirect:/verificar";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", mensagemErro(e, "Não foi possível verificar o código."));
            ra.addFlashAttribute("email", email);
            return "redirect:/verificar";
        }
    }

    @PostMapping("/verificar/reenviar")
    public String reenviar(@RequestParam String email, RedirectAttributes ra) {
        try {
            authService.reenviarCodigo(email);
            ra.addFlashAttribute("sucesso", "Novo código enviado para o seu e-mail.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", mensagemErro(e, "Não foi possível reenviar o código."));
        }
        ra.addFlashAttribute("email", email);
        return "redirect:/verificar";
    }

    @GetMapping("/recuperar")
    public String recuperar(Model model) {
        model.addAttribute("modoDemo", emailService.isModoDemo());
        return "auth/recuperar";
    }

    @PostMapping("/recuperar")
    public String solicitarRecuperacao(@RequestParam String email, RedirectAttributes ra) {
        try {
            authService.solicitarRecuperacao(email);
            ra.addAttribute("email", email.trim().toLowerCase());
            ra.addFlashAttribute("sucesso", "Se o e-mail estiver cadastrado, enviamos um código de recuperação.");
            return "redirect:/recuperar/codigo";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/recuperar";
        }
    }

    @GetMapping("/recuperar/codigo")
    public String paginaCodigo(@RequestParam(required = false) String email, Model model) {
        if (email != null) {
            model.addAttribute("email", email);
        } else if (!model.containsAttribute("email")) {
            model.addAttribute("email", "");
        }
        model.addAttribute("modoDemo", emailService.isModoDemo());
        return "auth/recuperar-codigo";
    }

    @PostMapping("/recuperar/codigo")
    public String validarCodigo(@RequestParam String email,
                                @RequestParam String codigo,
                                RedirectAttributes ra) {
        try {
            validarCodigo(codigo);
            if (!authService.isCodigoRecuperacaoValido(email, codigo)) {
                throw new IllegalArgumentException("Código inválido ou expirado. Solicite uma nova recuperação.");
            }
            ra.addAttribute("email", email.trim().toLowerCase());
            ra.addAttribute("codigo", codigo.trim());
            // O código é validado novamente no submit da nova senha (junto com a troca).
            return "redirect:/recuperar/nova-senha";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", mensagemErro(e, "Código inválido."));
            ra.addFlashAttribute("email", email);
            return "redirect:/recuperar/codigo";
        }
    }

    @GetMapping("/recuperar/nova-senha")
    public String paginaNovaSenha(@RequestParam(required = false) String email,
                                  @RequestParam(required = false) String codigo,
                                  Model model) {
        if (email != null) {
            model.addAttribute("email", email);
        } else if (!model.containsAttribute("email")) {
            model.addAttribute("email", "");
        }
        if (codigo != null) {
            model.addAttribute("codigo", codigo);
        } else if (!model.containsAttribute("codigo")) {
            model.addAttribute("codigo", "");
        }
        return "auth/recuperar-nova-senha";
    }

    @PostMapping("/recuperar/nova-senha")
    public String novaSenha(@RequestParam String email,
                            @RequestParam String codigo,
                            @RequestParam String senha,
                            @RequestParam String confirmacaoSenha,
                            RedirectAttributes ra) {
        try {
            validarCodigo(codigo);
            if (!senha.equals(confirmacaoSenha)) {
                throw new IllegalArgumentException("As senhas não conferem.");
            }
            if (senha.length() < 6) {
                throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
            }
            authService.redefinirSenha(email, codigo, senha);
            ra.addFlashAttribute("sucesso", "Senha redefinida com sucesso. Faça login com a nova senha.");
            return "redirect:/login";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", mensagemErro(e, "Não foi possível redefinir a senha."));
            ra.addFlashAttribute("email", email);
            ra.addFlashAttribute("codigo", codigo);
            return "redirect:/recuperar/nova-senha";
        }
    }

    /** Caixa de entrada local do MODO DEMO (sem SMTP). */
    @GetMapping("/email-demo")
    public String caixaDemo(@RequestParam(required = false) String email, Model model, RedirectAttributes ra) {
        if (!emailService.isModoDemo()) {
            ra.addFlashAttribute("erro", "A caixa de e-mails locais está desativada quando o SMTP está configurado.");
            return "redirect:/login";
        }
        String destinatario = (email == null || email.isBlank()) ? "demo@meudinheiro.com" : email.trim().toLowerCase();
        List<EmailDemo> emails = emailService.caixaDeEntradaDemo(destinatario);
        model.addAttribute("destinatario", destinatario);
        model.addAttribute("emails", emails);
        return "auth/email-demo";
    }

    private void validarCadastro(String nome, String email, String senha, String confirmacaoSenha) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome completo.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        }
        if (!senha.equals(confirmacaoSenha)) {
            throw new IllegalArgumentException("As senhas não conferem.");
        }
    }

    private void validarCodigo(String codigo) {
        if (codigo == null || !CODIGO_PATTERN.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException("Digite um código de 6 dígitos.");
        }
    }

    private String mensagemErro(Exception e, String fallback) {
        return (e.getMessage() == null || e.getMessage().isBlank()) ? fallback : e.getMessage();
    }
}
