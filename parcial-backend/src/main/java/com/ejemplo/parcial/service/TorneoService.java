package com.ejemplo.parcial.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.ejemplo.parcial.repository.repositoryTorneo;
import com.ejemplo.parcial.model.Torneo;
import java.util.List;
import java.util.UUID;

@Service
public class TorneoService {
    
    @Autowired
    private repositoryTorneo repo;

    public List<Torneo> findAll() { 
        return repo.findAll(); 
    }
    
    public Torneo save(Torneo t) { 
        return repo.save(t); 
    }
    
    public Torneo findById(UUID id) { 
        return repo.findById(id).orElse(null); 
    }
    
    public Torneo update(UUID id, Torneo t) {
        Torneo existing = findById(id);
        if (existing != null) {
            existing.setNombre(t.getNombre());
            existing.setDeporte(t.getDeporte());
            existing.setFechaInicio(t.getFechaInicio());
            existing.setCiudad(t.getCiudad());
            return repo.save(existing);
        }
        return null;
    }
    
    public void delete(UUID id) { 
        repo.deleteById(id); 
    }
}
