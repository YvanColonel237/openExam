package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.ProfesseurRequestDTO;
import com.OpenExam.openExam.dto.ProfesseurResponseDTO;
import com.OpenExam.openExam.dto.ProfesseurCreateRequestDTO; // <-- NOUVEAU
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.service.ProfesseurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

//@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/professeurs")
public class ProfesseurController {

    private final ProfesseurService professeurService;

    public ProfesseurController(ProfesseurService professeurService) {
        this.professeurService = professeurService;
    }

    // --- Récupérer tous les professeurs (ADMIN seulement) ---
    @GetMapping
    // @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<List<ProfesseurResponseDTO>> getAllProfesseurs() {
        List<ProfesseurResponseDTO> professeurs = professeurService.getAllProfesseurs();
        return ResponseEntity.ok(professeurs);
    }

    // --- Créer un nouveau professeur (ADMIN seulement) ---
    @PostMapping
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<ProfesseurResponseDTO> createProfesseur(@RequestBody ProfesseurCreateRequestDTO createRequestDTO) {
        try {
            ProfesseurResponseDTO createdProfesseur = professeurService.createProfesseur(createRequestDTO);
            return new ResponseEntity<>(createdProfesseur, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }


    // --- Récupérer un professeur par ID ---
    // Accessible aux ADMIN (n'importe quel ID) et PROFESSEUR (son propre ID)
    @GetMapping("/{id}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR')")
    public ResponseEntity<ProfesseurResponseDTO> getProfesseurById(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Si l'utilisateur est un PROFESSEUR, il doit s'assurer qu'il demande son propre ID
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSEUR"))) {
            String userEmail = authentication.getName();
            ProfesseurResponseDTO currentUserProfile = professeurService.getProfesseurProfileByEmail(userEmail)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Profil professeur non trouvé pour l'utilisateur connecté."));

            if (!currentUserProfile.getIdProfesseur().equals(id)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Vous ne pouvez consulter que votre propre profil.");
            }
        }

        // Si ADMINISTRATEUR ou si le PROFESSEUR demande son propre ID
        return professeurService.getProfesseurById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur non trouvé avec l'ID : " + id));
    }

    // --- Récupérer le profil du PROFESSEUR connecté ---
    // Endpoint pratique pour qu'un professeur accède directement à son profil sans connaître son ID
    //@GetMapping("/profile")
    //@PreAuthorize("hasRole('PROFESSEUR')") // Accessible uniquement aux PROFESSEURS
    public ResponseEntity<ProfesseurResponseDTO> getSelfProfesseurProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName(); // L'email de l'utilisateur est son nom d'utilisateur dans Spring Security

        return professeurService.getProfesseurProfileByEmail(userEmail)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil professeur non trouvé pour l'utilisateur connecté."));
    }

    // --- Mettre à jour un professeur par ID ---
    // Accessible aux ADMIN (n'importe quel ID) et PROFESSEUR (son propre ID)
    @PutMapping("/{id}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR')")
    public ResponseEntity<ProfesseurResponseDTO> updateProfesseur(@PathVariable Integer id, @RequestBody ProfesseurRequestDTO requestDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Si l'utilisateur est un PROFESSEUR, il doit s'assurer qu'il met à jour son propre ID
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSEUR"))) {
            String userEmail = authentication.getName();
            ProfesseurResponseDTO currentUserProfile = professeurService.getProfesseurProfileByEmail(userEmail)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Profil professeur non trouvé pour l'utilisateur connecté."));

            if (!currentUserProfile.getIdProfesseur().equals(id)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé. Vous ne pouvez mettre à jour que votre propre profil.");
            }
        }

        // Si ADMINISTRATEUR ou si le PROFESSEUR met à jour son propre ID
        try {
            return professeurService.updateProfesseur(id, requestDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur non trouvé avec l'ID : " + id));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour le professeur : " + e.getMessage());
        }
    }

    // --- Mettre à jour le profil du PROFESSEUR connecté ---
    // Endpoint pratique pour qu'un professeur puisse mettre à jour son propre profil
    @PutMapping("/profile")
    //@PreAuthorize("hasRole('PROFESSEUR')") // Accessible uniquement aux PROFESSEURS
    public ResponseEntity<ProfesseurResponseDTO> updateSelfProfesseurProfile(@RequestBody ProfesseurRequestDTO requestDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName(); // L'email de l'utilisateur connecté

        try {
            return professeurService.updateSelfProfesseurProfile(userEmail, requestDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil professeur non trouvé pour l'utilisateur connecté."));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour votre profil professeur : " + e.getMessage());
        }
    }

    // --- Supprimer un professeur (ADMIN seulement) ---
    @DeleteMapping("/{id}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<Void> deleteProfesseur(@PathVariable Integer id) {
        if (professeurService.deleteProfesseur(id)) {
            return ResponseEntity.noContent().build();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur non trouvé avec l'ID : " + id);
    }
}