package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.CandidatRequestDTO;
import com.OpenExam.openExam.dto.CandidatResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.modeles.Epreuve; // Importez l'entité Epreuve
import com.OpenExam.openExam.service.CandidatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set; // Importez la classe Set

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/candidats")
public class CandidatController {

    private final CandidatService candidatService;

    public CandidatController(CandidatService candidatService) {
        this.candidatService = candidatService;
    }

    // --- Récupérer tous les candidats (ADMIN seulement) ---
    @GetMapping
    // @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<List<CandidatResponseDTO>> getAllCandidats() {
        List<CandidatResponseDTO> candidats = candidatService.getAllCandidats();
        return ResponseEntity.ok(candidats);
    }

    // --- Récupérer un candidat par ID ---
    @GetMapping("/{id}")
    // @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'CANDIDAT')")
    public ResponseEntity<CandidatResponseDTO> getCandidatById(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CANDIDAT"))) {
            String userEmail = authentication.getName();
            CandidatResponseDTO currentUserProfile = candidatService.getCandidatProfileByEmail(userEmail)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Profil candidat non trouvé pour l'utilisateur connecté."));

            if (!currentUserProfile.getIdCandidat().equals(id)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Vous ne pouvez consulter que votre propre profil.");
            }
        }

        return candidatService.getCandidatById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé avec l'ID : " + id));
    }

    // --- Récupérer le profil du CANDIDAT connecté ---
    @GetMapping("/profile")
    // @PreAuthorize("hasRole('CANDIDAT')")
    public ResponseEntity<CandidatResponseDTO> getSelfCandidatProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        return candidatService.getCandidatProfileByEmail(userEmail)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil candidat non trouvé pour l'utilisateur connecté."));
    }

    // --- Mettre à jour un candidat par ID ---
    @PutMapping("/{id}")
    // @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'CANDIDAT')")
    public ResponseEntity<CandidatResponseDTO> updateCandidat(@PathVariable Integer id, @RequestBody CandidatRequestDTO requestDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CANDIDAT"))) {
            String userEmail = authentication.getName();
            CandidatResponseDTO currentUserProfile = candidatService.getCandidatProfileByEmail(userEmail)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Profil candidat non trouvé pour l'utilisateur connecté."));

            if (!currentUserProfile.getIdCandidat().equals(id)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Vous ne pouvez mettre à jour que votre propre profil.");
            }
        }

        try {
            return candidatService.updateCandidat(id, requestDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé avec l'ID : " + id));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour le candidat : " + e.getMessage());
        }
    }

    // --- Mettre à jour le profil du CANDIDAT connecté ---
    @PutMapping("/profile")
    // @PreAuthorize("hasRole('CANDIDAT')")
    public ResponseEntity<CandidatResponseDTO> updateSelfCandidatProfile(@RequestBody CandidatRequestDTO requestDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        try {
            return candidatService.updateSelfCandidatProfile(userEmail, requestDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil candidat non trouvé pour l'utilisateur connecté."));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour votre profil candidat : " + e.getMessage());
        }
    }

    // --- Supprimer un candidat (ADMIN seulement) ---
    @DeleteMapping("/{id}")
    // @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<Void> deleteCandidat(@PathVariable Integer id) {
        if (candidatService.deleteCandidat(id)) {
            return ResponseEntity.noContent().build();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé avec l'ID : " + id);
    }

    // --- NOUVEAUX ENDPOINTS POUR GÉRER LES FAVORIS ---

    // Ajouter une épreuve aux favoris d'un candidat
    @PostMapping("/favorites/{codeEpreuve}")
    //@PreAuthorize("hasRole('CANDIDAT')")
    public ResponseEntity<CandidatResponseDTO> addFavoriteEpreuve(@PathVariable String codeEpreuve) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        Integer candidatId = candidatService.getCandidatProfileByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé pour l'utilisateur connecté."))
                .getIdCandidat();

        return candidatService.addFavoriteEpreuve(candidatId, codeEpreuve)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat ou épreuve non trouvée."));
    }

    // Retirer une épreuve des favoris d'un candidat
    @DeleteMapping("/favorites/{codeEpreuve}")
    //@PreAuthorize("hasRole('CANDIDAT')")
    public ResponseEntity<CandidatResponseDTO> removeFavoriteEpreuve(@PathVariable String codeEpreuve) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        Integer candidatId = candidatService.getCandidatProfileByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé pour l'utilisateur connecté."))
                .getIdCandidat();

        return candidatService.removeFavoriteEpreuve(candidatId, codeEpreuve)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat ou épreuve non trouvée."));
    }

    // Récupérer la liste des épreuves favorites d'un candidat
    @GetMapping("/favorites")
    //@PreAuthorize("hasRole('CANDIDAT')")
    public ResponseEntity<Set<Epreuve>> getFavoriteEpreuves() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        Integer candidatId = candidatService.getCandidatProfileByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé pour l'utilisateur connecté."))
                .getIdCandidat();

        Set<Epreuve> favorites = candidatService.getFavoriteEpreuves(candidatId);
        if (favorites != null) {
            return ResponseEntity.ok(favorites);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat non trouvé avec l'ID : " + candidatId);
        }
    }
}