package com.ejemplo.parcial.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.ejemplo.parcial.service.TorneoService;
import com.ejemplo.parcial.model.Torneo;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/torneos")
@CrossOrigin(origins = "*") // Para que el frontend en Angular se conecte
public class controllerTorneo {
    
    @Autowired
    private TorneoService service;

    @GetMapping("/todos")
    public List<Torneo> getTodos() {
        return service.findAll();
    }

    @PostMapping("/crear")
    public Torneo guardar(@RequestBody Torneo t) {
        return service.save(t);
    }

    @PutMapping("/actualizar/{id}")
    public Torneo actualizar(@PathVariable UUID id, @RequestBody Torneo t) {
        return service.update(id, t);
    }

    @DeleteMapping("/eliminar/{id}")
    public void eliminar(@PathVariable UUID id) {
        service.delete(id);
    }

    @GetMapping("/buscar/{id}")
    public Torneo buscar(@PathVariable UUID id) {
        return service.findById(id);
    }

    
    
    
}
