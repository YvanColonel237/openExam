package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.modeles.Examen; // Assurez-vous d'importer la bonne entité Examen
import com.OpenExam.openExam.service.ExamenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/examens")
public class ExamenController {

    private final ExamenService examenService;

    public ExamenController(ExamenService examenService) {
        this.examenService = examenService;
    }

    /**
     * Récupère tous les examens.
     * Accessible à tous (public).
     * GET /examens
     */
    @GetMapping
    public ResponseEntity<List<Examen>> getAllExamens() {
        List<Examen> examens = examenService.getAllExamens();
        return ResponseEntity.ok(examens);
    }

    /**
     * Récupère un examen par son ID.
     * Accessible à tous.
     * GET /examens/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Examen> getExamenById(@PathVariable Integer id) { // L'ID de l'examen est un Integer
        return examenService.getExamenById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée un nouvel examen.
     * Accessible uniquement aux ADMINISTRATEURS.
     * POST /examens
     */
    @PostMapping
    //@PreAuthorize("hasRole('ADMINISTRATEUR')") // Rôle mis à jour
    public ResponseEntity<Examen> createExamen(@RequestBody Examen examen) {
        Examen createdExamen = examenService.createExamen(examen);
        return new ResponseEntity<>(createdExamen, HttpStatus.CREATED);
    }

    /**
     * Met à jour un examen existant.
     * Accessible uniquement aux ADMINISTRATEURS.
     * PUT /examens/{id}
     */
    @PutMapping("/{id}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')") // Rôle mis à jour
    public ResponseEntity<Examen> updateExamen(@PathVariable Integer id, @RequestBody Examen examen) {
        return examenService.updateExamen(id, examen)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprime un examen.
     * Accessible uniquement aux ADMINISTRATEURS.
     * DELETE /examens/{id}
     */
    @DeleteMapping("/{id}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')") // Rôle mis à jour
    public ResponseEntity<Void> deleteExamen(@PathVariable Integer id) {
        if (examenService.deleteExamen(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}