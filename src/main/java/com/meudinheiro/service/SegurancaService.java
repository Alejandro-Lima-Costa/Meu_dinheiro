package com.meudinheiro.service;

import com.meudinheiro.domain.SegurancaConfig;
import com.meudinheiro.repository.SegurancaConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de segurança/bloqueio da aplicação.
 */
@Service
public class SegurancaService {

    public static final Long CONFIG_ID = 1L;

    private final SegurancaConfigRepository repository;

    public SegurancaService(SegurancaConfigRepository repository) {
        this.repository = repository;
    }

    public SegurancaConfig obterConfiguracao() {
        return repository.findById(CONFIG_ID).orElseGet(() -> {
            SegurancaConfig config = new SegurancaConfig(CONFIG_ID, false, true, true, "1234");
            return repository.save(config);
        });
    }

    @Transactional
    public SegurancaConfig alternarBloqueio() {
        SegurancaConfig config = obterConfiguracao();
        config.alternarBloqueio();
        return repository.save(config);
    }

    @Transactional
    public SegurancaConfig atualizar(boolean protecaoSenha, boolean alertaGastos, String pin) {
        SegurancaConfig config = obterConfiguracao();
        config.setProtecaoSenha(protecaoSenha);
        config.setAlertaGastos(alertaGastos);
        if (pin != null && !pin.isBlank()) {
            config.setPin(pin.trim());
        }
        return repository.save(config);
    }

    public boolean isBloqueado() {
        return obterConfiguracao().isBloqueado();
    }
}
