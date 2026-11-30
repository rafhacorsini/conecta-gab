package com.fiapChallenge.GAB.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "diretrizId")
@Entity
@Table(name = "TB_GAB_DIRETRIZ")
public class Diretriz {


    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "SEQ_DIRETRIZ"
    )
    @SequenceGenerator(
            name = "SEQ_DIRETRIZ",
            sequenceName = "SEQ_DIRETRIZ",
            allocationSize = 1
    )
    @Column(name = "id_diretriz")
    private Long diretrizId;

    private String titulo;
    private String diretriz;

    @Column(name = "data_publicacao")
    private LocalDate dataPublicado;

    @Column(name = "data_encerramento")
    private LocalDate dataEncerrado;

    @Column(name = "id_lider")
    private String liderId;

}
