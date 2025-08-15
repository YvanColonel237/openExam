// Dans com.OpenExam.openExam.controller/MatiereController.java

package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.MatiereRequestDTO;
import com.OpenExam.openExam.dto.MatiereResponseDTO;
import com.OpenExam.openExam.service.MatiereService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


//@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/matieres") // Chemin d'API standardisé
public class MatiereController {

    private final MatiereService matiereService;

    public MatiereController(MatiereService matiereService) {
        this.matiereService = matiereService;
    }

    /**
     * Récupère toutes les matières.
     * Accessible à tous les rôles authentifiés.
     * GET /api/matieres
     */
    @GetMapping
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<List<MatiereResponseDTO>> getAllMatieres() {
        List<MatiereResponseDTO> matieres = matiereService.getAllMatieres();
        return ResponseEntity.ok(matieres);
    }

    /**
     * Récupère une matière par son code (ID).
     * Accessible à tous les rôles authentifiés.
     * GET /api/matieres/{codeMatiere}
     */
    @GetMapping("/{codeMatiere}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<MatiereResponseDTO> getMatiereByCode(@PathVariable String codeMatiere) { // <-- CHANGEMENT ICI : String pour l'ID
        Optional<MatiereResponseDTO> matiere = matiereService.getMatiereByCode(codeMatiere); // <-- CHANGEMENT ICI : Appel du service
        return matiere.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée une nouvelle matière et l'associe à un niveau.
     * Accessible uniquement aux ADMINISTRATEURS.
     * POST /api/matieres
     * Corps (JSON): { "codeMatiere": "...", "libelleMatiere": "..." }
     * Paramètres de requête: ?niveauId=1
     */
    @PostMapping
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<MatiereResponseDTO> createMatiere(
            @RequestBody MatiereRequestDTO matiereRequestDTO,
            @RequestParam(value = "niveauId") Integer niveauId) { // Ce paramètre est OBLIGATOIRE par défaut
        try {
            MatiereResponseDTO createdMatiere = matiereService.createMatiere(matiereRequestDTO, niveauId);
            return new ResponseEntity<>(createdMatiere, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    /**
     * Met à jour une matière existante par son code (ID).
     * Accessible uniquement aux ADMINISTRATEURS.
     * PUT /api/matieres/{codeMatiere}
     * Corps (JSON): { "codeMatiere": "...", "libelleMatiere": "..." }
     * Paramètres de requête: ?niveauId=1
     */
    @PutMapping("/{codeMatiere}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<MatiereResponseDTO> updateMatiere(
            @PathVariable String codeMatiere, // <-- CHANGEMENT ICI : String pour l'ID
            @RequestBody MatiereRequestDTO matiereRequestDTO,
            @RequestParam(value = "niveauId") Integer niveauId) { // NiveauId est requis
        try {
            Optional<MatiereResponseDTO> updatedMatiere = matiereService.updateMatiere(codeMatiere, matiereRequestDTO, niveauId); // <-- CHANGEMENT ICI : Appel du service
            return updatedMatiere.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    /**
     * Supprime une matière par son code (ID).
     * Accessible uniquement aux ADMINISTRATEURS.
     * DELETE /api/matieres/{codeMatiere}
     */
    @DeleteMapping("/{codeMatiere}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<Void> deleteMatiere(@PathVariable String codeMatiere) { // <-- CHANGEMENT ICI : String pour l'ID
        if (matiereService.deleteMatiere(codeMatiere)) { // <-- CHANGEMENT ICI : Appel du service
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}