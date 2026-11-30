package com.fiapChallenge.GAB.dto;

import com.fiapChallenge.GAB.model.Ideia;
import java.time.LocalDate;

public record IdeiaExibirDTO(
        Long idIdeia,
        String titulo,
        String descricao,
        String divisao,
        String status,
        LocalDate dataEnvio,
        String nomeUsuario // Mostramos apenas o nome do criador por segurança
) {
    // Esse construtor serve para transformar uma Entidade "Ideia" em um "IdeiaExibirDTO" automaticamente
    public IdeiaExibirDTO(Ideia ideia) {
        this(
                ideia.getIdIdeia(),
                ideia.getTitulo(),
                ideia.getDescricao(),
                ideia.getDivisao(),
                ideia.getStatus(),
                ideia.getDataEnvio(),
                ideia.getUsuario() != null ? ideia.getUsuario().getNome() : null
        );
    }
}