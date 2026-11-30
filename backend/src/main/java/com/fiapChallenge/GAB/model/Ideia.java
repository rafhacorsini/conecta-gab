package com.fiapChallenge.GAB.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

    @Entity
    @Table(name = "TB_GAB_IDEIA")
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode(of = "idIdeia")
    public class Ideia {

        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_gab_ideia")
        @SequenceGenerator(name = "seq_gab_ideia", sequenceName = "SEQ_TB_GAB_IDEIA", allocationSize = 1)
        @Column(name = "ID_IDEIA")
        private Long idIdeia;

        @Column(name = "TITULO", nullable = false, length = 100)
        private String titulo;

        @Column(name = "DESCRICAO", nullable = false, length = 1000)
        private String descricao;

        @Column(name = "DIVISAO")
        private String divisao;

        @Column(name = "STATUS")
        private String status;

        @Column(name = "DATA_ENVIO")
        private LocalDate dataEnvio;

        @ManyToOne
        @JoinColumn(name = "ID_USUARIO", nullable = false)
        private Usuario usuario;

        @ManyToOne
        @JoinColumn(name = "ID_DIRETRIZ", nullable = false)
        private Diretriz diretriz;

    }
