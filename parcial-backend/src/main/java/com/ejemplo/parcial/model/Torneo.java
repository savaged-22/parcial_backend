package com.ejemplo.parcial.model;

import java.util.List;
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
@Table(name = "Torneo")
@Filter(name = "Torneo", condition = "torneo_id = :torneo_Id")
public class Torneo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String deporte;

    @Column(nullable = false)
    private String fechaInicio;

    @Column(nullable = false)
    private String ciudad;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipo_id", nullable = false)
    private List<Equipo> equipos_list;
    
    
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
