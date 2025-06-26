package com.example.autos.controller;

import com.example.autos.model.Auto;
import com.example.autos.repository.AutoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/autos")
public class RestAutoController {

    private final AutoRepository autoRepo;

    public RestAutoController(AutoRepository autoRepo) {
        this.autoRepo = autoRepo;
    }

    @GetMapping
    public Iterable<Auto> getAll() {
        return autoRepo.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Auto create(@RequestBody Auto auto) {
        return autoRepo.save(auto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Auto> update(@PathVariable Long id, @RequestBody Auto updated) {
        Optional<Auto> existing = autoRepo.findById(id);
        if (existing.isEmpty()) return ResponseEntity.notFound().build();
        Auto auto = existing.get();
        auto.setMake(updated.getMake());
        auto.setModel(updated.getModel());
        auto.setYear(updated.getYear());
        return ResponseEntity.ok(autoRepo.save(auto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!autoRepo.existsById(id)) return ResponseEntity.notFound().build();
        autoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}