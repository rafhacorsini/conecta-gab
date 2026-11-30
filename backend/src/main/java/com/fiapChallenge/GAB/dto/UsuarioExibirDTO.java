package com.fiapChallenge.GAB.dto;

import com.fiapChallenge.GAB.model.Usuario;

public record UsuarioExibirDTO(
        Long usuarioId,
        String nome,
        String matricula,
        String cargo,
        String perfilAcesso,
        String senha,
        String pontuacao
) {

    public UsuarioExibirDTO(Usuario usuario) {
        this(
                usuario.getUsuarioId(),
                usuario.getNome(),
                usuario.getMatricula(),
                usuario.getCargo(),
                usuario.getPerfilAcesso(),
                usuario.getSenha(),
                usuario.getPontuacao()
        );
    }
}