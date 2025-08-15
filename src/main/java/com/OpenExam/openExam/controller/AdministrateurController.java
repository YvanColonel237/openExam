package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.AdminSummaryResponseDTO;
import com.OpenExam.openExam.dto.AdministrateurRequestDTO;
import com.OpenExam.openExam.dto.AdministrateurResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.service.AdministrateurService;
import com.OpenExam.openExam.service.CandidatService;
import com.OpenExam.openExam.service.CorrectionService;
import com.OpenExam.openExam.service.EpreuveService;
import com.OpenExam.openExam.service.ExamenService;
import com.OpenExam.openExam.service.ProfesseurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/administrateurs")
public class AdministrateurController {

    private final AdministrateurService administrateurService;
    private final ProfesseurService professeurService;
    private final CandidatService candidatService;
    private final ExamenService examenService;
    private final EpreuveService epreuveService;
    private final CorrectionService correctionService;

    public AdministrateurController(
            AdministrateurService administrateurService,
            ProfesseurService professeurService,
            CandidatService candidatService,
            ExamenService examenService,
            EpreuveService epreuveService,
            CorrectionService correctionService
    ) {
        this.administrateurService = administrateurService;
        this.professeurService = professeurService;
        this.candidatService = candidatService;
        this.examenService = examenService;
        this.epreuveService = epreuveService;
        this.correctionService = correctionService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AdminSummaryResponseDTO> getAdminSummary() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Rôles de l'utilisateur connecté: " + authentication.getAuthorities());
        long totalAdministrateurs = administrateurService.countAll();
        long totalProfessors = professeurService.countAll();
        long totalCandidates = candidatService.countAll();
        long totalExams = examenService.countAll();
        long totalEpreuves = epreuveService.countAll();
        long totalCorrections = correctionService.countAll();

        AdminSummaryResponseDTO summaryDTO = new AdminSummaryResponseDTO(
                totalAdministrateurs,
                totalProfessors,
                totalCandidates,
                totalExams,
                totalEpreuves,
                totalCorrections
        );

        return ResponseEntity.ok(summaryDTO);
    }

    // --- Récupérer tous les administrateurs ---
    @GetMapping
    public ResponseEntity<List<AdministrateurResponseDTO>> getAllAdministrateurs() {
        List<AdministrateurResponseDTO> administrateurs = administrateurService.getAllAdministrateurs();
        return ResponseEntity.ok(administrateurs);
    }

    // --- Récupérer un administrateur par ID ---
    @GetMapping("/{id}")
    public ResponseEntity<AdministrateurResponseDTO> getAdministrateurById(@PathVariable Integer id) {
        return administrateurService.getAdministrateurById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrateur non trouvé avec l'ID : " + id));
    }

    // --- Récupérer le profil de l'ADMINISTRATEUR connecté ---
    @GetMapping("/profile")
    public ResponseEntity<AdministrateurResponseDTO> getSelfAdministrateurProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        return administrateurService.getAdministrateurProfileByEmail(userEmail)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil administrateur non trouvé pour l'utilisateur connecté."));
    }

    // --- Mettre à jour un administrateur par ID ---
    @PutMapping("/{id}")
    public ResponseEntity<AdministrateurResponseDTO> updateAdministrateur(@PathVariable Integer id, @RequestBody AdministrateurRequestDTO requestDTO) {
        try {
            return administrateurService.updateAdministrateur(id, requestDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrateur non trouvé avec l'ID : " + id));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour l'administrateur : " + e.getMessage());
        }
    }

    // --- Mettre à jour le profil de l'ADMINISTRATEUR connecté ---
    @PutMapping("/profile")
    public ResponseEntity<AdministrateurResponseDTO> updateSelfAdministrateurProfile(@RequestBody AdministrateurRequestDTO requestDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        try {
            return administrateurService.updateSelfAdministrateurProfile(userEmail, requestDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil administrateur non trouvé pour l'utilisateur connecté."));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour votre profil administrateur : " + e.getMessage());
        }
    }

    // --- Supprimer un administrateur ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdministrateur(@PathVariable Integer id) {
        long numberOfAdmins = administrateurService.getAllAdministrateurs().size();
        if (numberOfAdmins <= 1) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentAdminEmail = authentication.getName();
            Optional<AdministrateurResponseDTO> currentAdminProfile = administrateurService.getAdministrateurProfileByEmail(currentAdminEmail);

            if (currentAdminProfile.isPresent() && currentAdminProfile.get().getIdAdmin().equals(id)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Impossible de supprimer le dernier compte administrateur actif.");
            }
        }

        if (administrateurService.deleteAdministrateur(id)) {
            return ResponseEntity.noContent().build();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrateur non trouvé avec l'ID : " + id);
    }
}