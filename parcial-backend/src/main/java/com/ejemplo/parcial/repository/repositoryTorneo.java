package com.ejemplo.parcial.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ejemplo.parcial.model.Torneo;
import java.util.UUID;

@Repository
public interface repositoryTorneo extends JpaRepository<Torneo, UUID> {
    // funcion para buscar por el name
    public Torneo findByNombre(String name);
}
