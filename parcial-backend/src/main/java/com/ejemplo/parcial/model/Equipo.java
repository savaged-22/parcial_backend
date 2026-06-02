package com.ejemplo.parcial.model;

import java.util.UUID;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;


@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Equipo")
@Filter(name = "Equipo", condition = "equipo_id = :equipo_Id")
public class Equipo extends Torneo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String entrenador;

    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private UUID torneo_id;

   
    
    
    /*
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_usuario", nullable = false, length = 20)
    private TipoUsuario tipoUsuario = TipoUsuario.USUARIO;
    */

}
