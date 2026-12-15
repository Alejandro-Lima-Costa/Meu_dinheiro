package com.meudinheiro.service;

import com.meudinheiro.domain.ContaBancaria;
import com.meudinheiro.repository.ContaBancariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço da conexão bancária (simulada). Delega regras de estado ao objeto de domínio.
 */
@Service
public class ContaBancariaService {

    private final ContaBancariaRepository repository;

    public ContaBancariaService(ContaBancariaRepository repository) {
        this.repository = repository;
    }

    public List<ContaBancaria> listarTodas() {
        return repository.findAll();
    }

    @Transactional
    public ContaBancaria salvar(String banco, String titular, String numeroConta) {
        ContaBancaria conta = new ContaBancaria(banco, titular, numeroConta);
        return repository.save(conta);
    }

    @Transactional
    public void conectar(Long id) {
        ContaBancaria conta = buscar(id);
        conta.conectar();
        repository.save(conta);
    }

    @Transactional
    public void sincronizar(Long id) {
        ContaBancaria conta = buscar(id);
        conta.sincronizar(); // lança exceção se não estiver conectada (regra encapsulada)
        repository.save(conta);
    }

    @Transactional
    public void desconectar(Long id) {
        ContaBancaria conta = buscar(id);
        conta.desconectar();
        repository.save(conta);
    }

    @Transactional
    public void remover(Long id) {
        repository.deleteById(id);
    }

    private ContaBancaria buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Conta bancária não encontrada: " + id));
    }
}
