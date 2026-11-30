package com.fiapChallenge.GAB.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "idProjeto")
@Entity
@Table(name = "TB_GAB_PROJETO")
public class Projeto {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "SEQ_PROJETO"
    )
    @SequenceGenerator(
            name = "SEQ_PROJETO",
            sequenceName = "SEQ_PROJETO",
            allocationSize = 1
    )
@Column (name = "id_projeto")
    private Long idProjeto;

    @Column(name = "status_projeto")
    private String statusProjeto;

    @Column(name = "orcamento_estimado")
    private BigDecimal orcEstimado;

    @Column(name = "retorno_financeiro")
    private BigDecimal retornoFinanceiro;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @OneToOne
    @JoinColumn(name = "TB_GAB_ID_IDEIA", nullable = false)
    private Ideia ideia;


    @ManyToOne
    @JoinColumn(name = "ID_GESTOR", nullable = false)
    private Usuario gestor;


}
