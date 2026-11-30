package com.fiapChallenge.GAB.dto;

import com.fiapChallenge.GAB.model.Projeto;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoExibirDTO(
        Long idProjeto,
        String statusProjeto,
        BigDecimal orcEstimado,
        LocalDate dataInicio,

        // Dados da Ideia e de quem a criou (Colaborador)
        String tituloIdeia,
        String nomeColaborador,

        // Dados da Diretriz e de quem a publicou (Gestor)
        String tituloDiretriz,
        String nomeGestorDiretriz,

        // Dados do Líder que assinou o projeto agora
        String nomeLiderProjeto
) {
    public ProjetoExibirDTO(Projeto projeto) {
        this(
                projeto.getIdProjeto(),
                projeto.getStatusProjeto(),
                projeto.getOrcEstimado(),
                projeto.getDataInicio(),


                projeto.getIdeia().getTitulo(),
                projeto.getIdeia().getUsuario().getNome(), // Nome de quem deu a ideia


                projeto.getIdeia().getDiretriz().getTitulo(),
                projeto.getIdeia().getDiretriz().getLiderId(), // O gerente/gestor da diretriz

                // Líder que está criando o projeto hoje
                projeto.getGestor().getNome()
        );
    }
}