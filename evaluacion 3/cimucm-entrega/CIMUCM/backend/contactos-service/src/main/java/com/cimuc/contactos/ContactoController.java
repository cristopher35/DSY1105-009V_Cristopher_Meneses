package com.cimuc.contactos;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contactos")
public class ContactoController {

    private final ContactoRepository repo;

    public ContactoController(ContactoRepository repo) {
        this.repo = repo;
    }

    // READ: todos (los más recientes primero)
    @GetMapping
    public List<Contacto> listar() {
        return repo.findAllByOrderByFechaCreacionDesc();
    }

    // READ: uno
    @GetMapping("/{id}")
    public ResponseEntity<Contacto> obtener(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Contacto> crear(@Valid @RequestBody Contacto contacto) {
        contacto.setId(null);
        return ResponseEntity.status(201).body(repo.save(contacto));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Contacto> actualizar(@PathVariable Long id, @Valid @RequestBody Contacto datos) {
        return repo.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setEmail(datos.getEmail());
            existente.setTelefono(datos.getTelefono());
            existente.setAsunto(datos.getAsunto());
            existente.setMensaje(datos.getMensaje());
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
