package com.meudinheiro.repository;

import com.meudinheiro.domain.TokenRecuperacaoSenha;
import com.meudinheiro.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TokenRecuperacaoSenhaRepository extends JpaRepository<TokenRecuperacaoSenha, Long> {
    List<TokenRecuperacaoSenha> findTop5ByUsuarioOrderByCriadoEmDesc(Usuario usuario);
}
