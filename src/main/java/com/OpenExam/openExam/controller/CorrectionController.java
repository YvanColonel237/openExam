package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.CorrectionRequestDTO; // Importe le DTO de requête
import com.OpenExam.openExam.dto.CorrectionResponseDTO; // Importe le DTO de réponse
import com.OpenExam.openExam.exception.ResourceNotFoundException; // Pour une meilleure gestion des erreurs
import com.OpenExam.openExam.service.CorrectionService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException; // Pour les exceptions HTTP

import java.io.IOException;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/corrections")
public class CorrectionController {

    private final CorrectionService correctionService;

    public CorrectionController(CorrectionService correctionService) {
        this.correctionService = correctionService;
    }

    // --- Récupérer toutes les corrections ---
    @GetMapping
   // @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<List<CorrectionResponseDTO>> getAllCorrections() {
        List<CorrectionResponseDTO> corrections = correctionService.getAllCorrections();
        return ResponseEntity.ok(corrections);
    }

    // --- Récupérer une correction par ID ---
    @GetMapping("/{id}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<CorrectionResponseDTO> getCorrectionById(@PathVariable Integer id) {
        return correctionService.getCorrectionById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Correction non trouvée avec l'ID : " + id));
    }

    // --- Récupérer les corrections par code d'épreuve ---
    @GetMapping("/byEpreuve/{codeEpreuve}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')")
    public ResponseEntity<List<CorrectionResponseDTO>> getCorrectionsByEpreuveCode(@PathVariable String codeEpreuve) {
        List<CorrectionResponseDTO> corrections = correctionService.getCorrectionsByEpreuveCode(codeEpreuve);
        return ResponseEntity.ok(corrections);
    }

    // --- Créer une nouvelle correction ---
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR')")
    public ResponseEntity<CorrectionResponseDTO> createCorrection(
            @RequestPart("correction") CorrectionRequestDTO correctionDTO, // Utilise le DTO de requête
            @RequestPart(value = "documentFile", required = false) MultipartFile documentFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {
        try {
            CorrectionResponseDTO createdCorrection = correctionService.createCorrection(correctionDTO, documentFile, videoFile);
            return new ResponseEntity<>(createdCorrection, HttpStatus.CREATED);
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de créer la correction: " + e.getMessage());
        }
    }

    // --- Mettre à jour une correction existante ---
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR')")
    public ResponseEntity<CorrectionResponseDTO> updateCorrection(
            @PathVariable Integer id,
            @RequestPart("correction") CorrectionRequestDTO correctionDTO, // Utilise le DTO de requête
            @RequestPart(value = "newDocumentFile", required = false) MultipartFile newDocumentFile,
            @RequestPart(value = "newVideoFile", required = false) MultipartFile newVideoFile) {
        try {
            return correctionService.updateCorrection(id, correctionDTO, newDocumentFile, newVideoFile)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Correction non trouvée avec l'ID : " + id));
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de mettre à jour la correction: " + e.getMessage());
        }
    }

    // --- Supprimer une correction ---
    @DeleteMapping("/{id}")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<Void> deleteCorrection(@PathVariable Integer id) {
        if (correctionService.deleteCorrection(id)) {
            return ResponseEntity.noContent().build();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Correction non trouvée avec l'ID : " + id);
    }

    // --- Télécharger un fichier de correction (document ou vidéo) ---
    @GetMapping("/download/{fileName:.+}")
    //@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'PROFESSEUR', 'CANDIDAT')") // Accessible à tous les rôles pour le téléchargement
    public ResponseEntity<Resource> downloadCorrectionFile(@PathVariable String fileName) {
        try {
            Resource resource = correctionService.loadCorrectionFileAsResource(fileName); // Délègue au service
            String contentType = correctionService.getCorrectionFileContentType(fileName); // Délègue au service

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la lecture du fichier : " + fileName, e);
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fichier de correction non trouvé : " + fileName, e);
        }
    }
}