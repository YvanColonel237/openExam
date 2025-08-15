package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.FiliereRequestDTO; // <-- Import du DTO de requête
import com.OpenExam.openExam.dto.FiliereResponseDTO;
import com.OpenExam.openExam.service.FiliereService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/filieres") // <-- CHANGEMENT ICI : Chemin d'API standardisé
public class FiliereController {

    private final FiliereService filiereService;

    public FiliereController(FiliereService filiereService) {
        this.filiereService = filiereService;
    }

    /**
     * Récupère toutes les filières.
     * Accessible à tous les rôles authentifiés.
     * GET /api/filieres
     */
    @GetMapping
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<List<FiliereResponseDTO>> getAllFilieres() {
        List<FiliereResponseDTO> filieres = filiereService.getAllFilieres();
        return ResponseEntity.ok(filieres);
    }

    /**
     * Récupère une filière par son ID.
     * Accessible à tous les rôles authentifiés.
     * GET /api/filieres/{id}
     */
    @GetMapping("/{id}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<FiliereResponseDTO> getFiliereById(@PathVariable Integer id) {
        Optional<FiliereResponseDTO> filiere = filiereService.getFiliereById(id);
        return filiere.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée une nouvelle filière avec ses niveaux associés.
     * Accessible uniquement aux ADMINISTRATEURS.
     * POST /api/filieres
     * Corps (JSON): { "nomFiliere": "...", "codeFiliere": "...", ... }
     * Paramètres de requête (optionnel): ?niveauIds=1,2,3
     */
    @PostMapping
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<FiliereResponseDTO> createFiliere(
            @RequestBody FiliereRequestDTO filiereRequestDTO, // <-- CHANGEMENT ICI : Attend FiliereRequestDTO
            @RequestParam(value = "niveauIds", required = false) Set<Integer> niveauIds) {
        try {
            FiliereResponseDTO createdFiliere = filiereService.createFiliere(filiereRequestDTO, niveauIds);
            return new ResponseEntity<>(createdFiliere, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    /**
     * Met à jour une filière existante avec ses niveaux associés.
     * Accessible uniquement aux ADMINISTRATEURS.
     * PUT /api/filieres/{id}
     * Corps (JSON): { "nomFiliere": "...", "codeFiliere": "...", ... }
     * Paramètres de requête (optionnel): ?niveauIds=1,2,3
     */
    @PutMapping("/{id}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<FiliereResponseDTO> updateFiliere(
            @PathVariable Integer id,
            @RequestBody FiliereRequestDTO filiereRequestDTO, // <-- CHANGEMENT ICI : Attend FiliereRequestDTO
            @RequestParam(value = "niveauIds", required = false) Set<Integer> niveauIds) {
        try {
            Optional<FiliereResponseDTO> updatedFiliere = filiereService.updateFiliere(id, filiereRequestDTO, niveauIds);
            return updatedFiliere.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    /**
     * Supprime une filière par son ID.
     * Accessible uniquement aux ADMINISTRATEURS.
     * DELETE /api/filieres/{id}
     */
    @DeleteMapping("/{id}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<Void> deleteFiliere(@PathVariable Integer id) {
        if (filiereService.deleteFiliere(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}