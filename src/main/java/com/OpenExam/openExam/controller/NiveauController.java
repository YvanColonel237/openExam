package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.NiveauRequestDTO; // <-- Import this DTO for incoming requests
import com.OpenExam.openExam.dto.NiveauResponseDto;
import com.OpenExam.openExam.service.NiveauService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set; // Make sure Set is imported for collection of IDs


//@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/niveaux")
public class NiveauController {

    private final NiveauService niveauService;

    public NiveauController(NiveauService niveauService) {
        this.niveauService = niveauService;
    }

    /**
     * Récupère tous les niveaux.
     * Accessible à tous les rôles authentifiés.
     * GET /api/niveaux
     */
    @GetMapping
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<List<NiveauResponseDto>> getAllNiveaux() {
        List<NiveauResponseDto> niveaux = niveauService.getAllNiveaux();
        return ResponseEntity.ok(niveaux);
    }

    /**
     * Récupère un niveau par son ID.
     * Accessible à tous les rôles authentifiés.
     * GET /api/niveaux/{idNiveau}
     */
    @GetMapping("/{idNiveau}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<NiveauResponseDto> getNiveauById(@PathVariable Integer idNiveau) {
        return niveauService.getNiveauById(idNiveau)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée un nouveau niveau avec ses filières associées.
     * Accessible uniquement aux ADMINISTRATEURS.
     * POST /api/niveaux
     * Corps (JSON): { "nomNiveau": "..." }
     * Paramètres de requête (optionnel): ?filiereIds=1,2,3
     */
    @PostMapping
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<NiveauResponseDto> createNiveau(
            @RequestBody NiveauRequestDTO niveauRequestDTO, // <-- CORRECTED: Expect NiveauRequestDTO for input
            @RequestParam(value = "filiereIds", required = false) Set<Integer> filiereIds) { // <-- CORRECTED: Add Set<Integer> for associated Filiere IDs
        try {
            NiveauResponseDto createdNiveau = niveauService.createNiveau(niveauRequestDTO, filiereIds);
            return new ResponseEntity<>(createdNiveau, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) { // Catches errors for invalid Filiere IDs
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) { // Catches uniqueness errors (e.g., duplicate nomNiveau)
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    /**
     * Met à jour un niveau existant avec ses filières associées.
     * Accessible uniquement aux ADMINISTRATEURS.
     * PUT /api/niveaux/{idNiveau}
     * Corps (JSON): { "nomNiveau": "..." }
     * Paramètres de requête (optionnel): ?filiereIds=1,2,3
     */
    @PutMapping("/{idNiveau}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<NiveauResponseDto> updateNiveau(
            @PathVariable Integer idNiveau,
            @RequestBody NiveauRequestDTO niveauRequestDTO, // <-- CORRECTED: Expect NiveauRequestDTO for input
            @RequestParam(value = "filiereIds", required = false) Set<Integer> filiereIds) { // <-- CORRECTED: Add Set<Integer> for associated Filiere IDs
        try {
            Optional<NiveauResponseDto> updatedNiveau = niveauService.updateNiveau(idNiveau, niveauRequestDTO, filiereIds);
            return updatedNiveau.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    /**
     * Supprime un niveau.
     * Accessible uniquement aux ADMINISTRATEURS.
     * DELETE /api/niveaux/{idNiveau}
     */
    @DeleteMapping("/{idNiveau}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<Void> deleteNiveau(@PathVariable Integer idNiveau) {
        if (niveauService.deleteNiveau(idNiveau)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}