package com.ejemplo.parcial.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

import com.ejemplo.parcial.model.Equipo;

@Repository
public interface repositoryEquipo extends JpaRepository<Equipo, UUID> {
    // encontrar equipo x categoria
    public Iterable<Equipo> findByCategoria(String cat);
}