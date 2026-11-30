package com.fiapChallenge.GAB.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;



@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "idLog")
@Entity
@Table(name = "TB_GAB_AUDITORIA")
public class Auditoria {


    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "SEQ_AUDITORIA"
    )
    @SequenceGenerator(
            name = "SEQ_AUDITORIA",
            sequenceName = "SEQ_AUDITORIA",
            allocationSize = 1
    )
    @Column(name = "id_log")
    private Long idLog;

    private String acao;
    private String descricao;

    @Column(name = "data_hora")
    private LocalDate dataHora;

    @ManyToOne
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "TB_GAB_IDEIA_ID_IDEIA", nullable = false)
    private Ideia ideia;
}
