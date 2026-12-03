package com.cimuc.proyectos;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proyectos")
public class ProyectoController {

    private final ProyectoRepository repo;

    public ProyectoController(ProyectoRepository repo) {
        this.repo = repo;
    }

    // READ: todos
    @GetMapping
    public List<Proyecto> listar() {
        return repo.findAll();
    }

    // READ: uno
    @GetMapping("/{id}")
    public ResponseEntity<Proyecto> obtener(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Proyecto> crear(@Valid @RequestBody Proyecto proyecto) {
        proyecto.setId(null);
        return ResponseEntity.status(201).body(repo.save(proyecto));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Proyecto> actualizar(@PathVariable Long id, @Valid @RequestBody Proyecto datos) {
        return repo.findById(id).map(existente -> {
            existente.setTitulo(datos.getTitulo());
            existente.setLineaInvestigacion(datos.getLineaInvestigacion());
            existente.setDescripcionCorta(datos.getDescripcionCorta());
            existente.setDescripcionCompleta(datos.getDescripcionCompleta());
            existente.setLider(datos.getLider());
            existente.setAnio(datos.getAnio());
            return ResponseEntity.ok(repo.save(existente));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
