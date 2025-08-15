package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.JournalTelechargementRequestDTO;
import com.OpenExam.openExam.dto.JournalTelechargementResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.service.JournalTelechargementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/journal-telechargements")
public class JournalTelechargementController {

    private final JournalTelechargementService journalTelechargementService;

    public JournalTelechargementController(JournalTelechargementService journalTelechargementService) {
        this.journalTelechargementService = journalTelechargementService;
    }

    // --- Enregistrer un événement de téléchargement ---
    // Accessible aux ADMINISTRATEURS et aux CANDIDATS
    @PostMapping

    public ResponseEntity<JournalTelechargementResponseDTO> recordDownload(@RequestBody JournalTelechargementRequestDTO requestDTO) {
        try {
            JournalTelechargementResponseDTO responseDTO = journalTelechargementService.recordDownload(requestDTO);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible d'enregistrer le téléchargement : " + e.getMessage());
        }
    }

    // --- Récupérer tout l'historique des téléchargements ---
    // Accessible uniquement aux ADMINISTRATEURS
    @GetMapping

    public ResponseEntity<List<JournalTelechargementResponseDTO>> getAllDownloadHistory() {
        List<JournalTelechargementResponseDTO> history = journalTelechargementService.getAllDownloadHistory();
        return ResponseEntity.ok(history);
    }

    // --- Récupérer un événement de téléchargement par ID ---
    // Accessible aux ADMINISTRATEURS et CANDIDATS (si c'est leur propre enregistrement)
    @GetMapping("/{id}")

    public ResponseEntity<JournalTelechargementResponseDTO> getDownloadHistoryById(@PathVariable Integer id) {
        JournalTelechargementResponseDTO journalEntry = journalTelechargementService.getDownloadHistoryById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Journal de téléchargement non trouvé avec l'ID : " + id));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CANDIDAT"))) {

        }

        return ResponseEntity.ok(journalEntry);
    }

    // --- Récupérer l'historique des téléchargements par Candidat ---
    // Accessible aux ADMINISTRATEURS (pour tout candidat) et aux CANDIDATS (pour eux-mêmes)
    @GetMapping("/byCandidat/{idCandidat}")

    public ResponseEntity<List<JournalTelechargementResponseDTO>> getDownloadHistoryByCandidat(@PathVariable Integer idCandidat) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Si l'utilisateur est un CANDIDAT, il ne peut voir que son propre historique
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CANDIDAT"))) {

        }

        try {
            List<JournalTelechargementResponseDTO> history = journalTelechargementService.getDownloadHistoryByCandidat(idCandidat);
            return ResponseEntity.ok(history);
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la récupération de l'historique : " + e.getMessage());
        }
    }
}