package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.EpreuveRequestDTO;
import com.OpenExam.openExam.dto.EpreuveResponseDTO;
import com.OpenExam.openExam.dto.JournalTelechargementRequestDTO;
import com.OpenExam.openExam.modeles.Epreuve;
import com.OpenExam.openExam.service.EpreuveService;
import com.OpenExam.openExam.service.JournalTelechargementService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/epreuves")
public class EpreuveController {

    private final EpreuveService epreuveService;
    private final JournalTelechargementService journalTelechargementService;

    public EpreuveController(EpreuveService epreuveService, JournalTelechargementService journalTelechargementService) {
        this.epreuveService = epreuveService;
        this.journalTelechargementService = journalTelechargementService;
    }

    @GetMapping
    public ResponseEntity<List<EpreuveResponseDTO>> getEpreuves(
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) Integer idExamen,
            @RequestParam(required = false) String codeMatiere,
            @RequestParam(required = false) Integer idFiliere,
            @RequestParam(required = false) Integer idNiveau,
            @RequestParam(required = false) String searchTerm) {

        List<EpreuveResponseDTO> epreuves = epreuveService.getEpreuvesByFilters(annee, idExamen, codeMatiere, idFiliere, idNiveau, searchTerm);
        return ResponseEntity.ok(epreuves);
    }

    @GetMapping("/{codeEpreuve}")
    public ResponseEntity<EpreuveResponseDTO> getEpreuveByCode(@PathVariable String codeEpreuve) {
        Optional<EpreuveResponseDTO> epreuve = epreuveService.getEpreuveByCode(codeEpreuve);
        return epreuve.map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Épreuve non trouvée avec le code : " + codeEpreuve));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EpreuveResponseDTO> createEpreuve(
            @RequestPart("epreuve") EpreuveRequestDTO epreuveRequestDTO,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            EpreuveResponseDTO createdEpreuve = epreuveService.createEpreuve(epreuveRequestDTO, file);
            return new ResponseEntity<>(createdEpreuve, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la création de l'épreuve : " + e.getMessage());
        }
    }

    @PutMapping(value = "/{codeEpreuve}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EpreuveResponseDTO> updateEpreuve(
            @PathVariable String codeEpreuve,
            @RequestPart("epreuve") EpreuveRequestDTO epreuveRequestDTO,
            @RequestPart(value = "newFile", required = false) MultipartFile newFile) {
        try {
            EpreuveResponseDTO updated = epreuveService.updateEpreuve(codeEpreuve, epreuveRequestDTO, newFile);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la mise à jour de l'épreuve : " + e.getMessage());
        }
    }

    @DeleteMapping("/{codeEpreuve}")
    public ResponseEntity<Void> deleteEpreuve(@PathVariable String codeEpreuve) {
        if (epreuveService.deleteEpreuve(codeEpreuve)) {
            return ResponseEntity.noContent().build();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Épreuve non trouvée avec le code : " + codeEpreuve);
    }

    @PutMapping("/increment-download/{codeEpreuve}")
    public ResponseEntity<EpreuveResponseDTO> incrementDownloadCount(@PathVariable String codeEpreuve) {
        Optional<EpreuveResponseDTO> updatedEpreuve = epreuveService.incrementDownloadCount(codeEpreuve);
        return updatedEpreuve.map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Épreuve non trouvée avec le code : " + codeEpreuve));
    }

    @GetMapping("/download/{codeEpreuve}")
    public ResponseEntity<Resource> downloadVideo(@PathVariable String codeEpreuve, HttpServletRequest request) {
        try {
            Epreuve epreuve = epreuveService.getEpreuveEntityByCode(codeEpreuve);
            String fileName = epreuve.getCheminFichier();

            if (fileName == null || fileName.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun fichier associé à cette épreuve.");
            }

            Resource resource = epreuveService.loadEpreuveFileAsResource(fileName);

            Integer idCandidat = 1;

            JournalTelechargementRequestDTO dto = new JournalTelechargementRequestDTO();
            dto.setIdCandidat(idCandidat);
            dto.setCodeEpreuve(codeEpreuve);
            journalTelechargementService.recordDownload(dto);

            String contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            if(contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (RuntimeException | IOException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}