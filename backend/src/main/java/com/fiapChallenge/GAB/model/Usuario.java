package com.fiapChallenge.GAB.model;


import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode (of = "usuarioId")
@Entity
@Table(name = "TB_USUARIO")
public class Usuario {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "SEQ_TB_USUARIO"
    )
    @SequenceGenerator(
            name = "SEQ_TB_USUARIO",
            sequenceName = "SEQ_TB_USUARIO",
            allocationSize = 1
    )
    @Column(name = "id_usuario")
    private Long usuarioId;


    private String nome;

    @Column(name = "numero_mat")
    private String matricula;  //Login (Único) NUMERO DE MATRICULA DO COLABORADOR QUE VAI ACESSAR
    private String senha;
    private String cargo;

    @Column(name = "perfil_acesso")
    private String perfilAcesso;

    private String pontuacao;  //marca qual a flag que vai conquistar

} // fecha public class usuario