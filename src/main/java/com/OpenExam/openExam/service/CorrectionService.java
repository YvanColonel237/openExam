package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.CorrectionRequestDTO;
import com.OpenExam.openExam.dto.CorrectionResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.modeles.Correction;
import com.OpenExam.openExam.modeles.Epreuve;
import com.OpenExam.openExam.modeles.Professeur;
import com.OpenExam.openExam.repository.CorrectionRepository;
import com.OpenExam.openExam.repository.EpreuveRepository;
import com.OpenExam.openExam.repository.ProfesseurRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CorrectionService {

    private final CorrectionRepository correctionRepository;
    private final EpreuveRepository epreuveRepository;
    private final ProfesseurRepository professeurRepository;
    private final FileStorageService fileStorageService;

    public CorrectionService(CorrectionRepository correctionRepository,
                             EpreuveRepository epreuveRepository,
                             ProfesseurRepository professeurRepository,
                             FileStorageService fileStorageService) {
        this.correctionRepository = correctionRepository;
        this.epreuveRepository = epreuveRepository;
        this.professeurRepository = professeurRepository;
        this.fileStorageService = fileStorageService;
    }

    // --- Méthodes de conversion Entité <-> DTO ---

    private CorrectionResponseDTO convertToDto(Correction correction) {
        if (correction == null) {
            return null;
        }
        CorrectionResponseDTO dto = new CorrectionResponseDTO();
        dto.setIdCorrection(correction.getIdCorrection());
        dto.setCheminDocument(correction.getCheminDocument());
        dto.setCheminVideo(correction.getCheminVideo());
        dto.setDateAjout(correction.getDateAjout());

        if (correction.getEpreuve() != null) {
            dto.setCodeEpreuve(correction.getEpreuve().getCodeEpreuve());
            dto.setLibelleEpreuve(correction.getEpreuve().getLibelleEpreuve());
        }
        if (correction.getProfesseur() != null) {
            dto.setIdProfesseur(correction.getProfesseur().getIdProfesseur());

        }
        // Ajouter le commentaire si vous l'avez ajouté à l'entité
        // dto.setCommentaire(correction.getCommentaire());
        return dto;
    }

    private Correction convertToEntity(CorrectionRequestDTO dto, Optional<Correction> existingCorrection) {
        Correction correction = existingCorrection.orElse(new Correction());

        // Si le champ commentaire est dans le DTO et l'entité
        // if (dto.getCommentaire() != null) {
        //     correction.setCommentaire(dto.getCommentaire());
        // }

        if (dto.getDateAjout() != null) {
            correction.setDateAjout(dto.getDateAjout());
        } else if (!existingCorrection.isPresent()) {
            correction.setDateAjout(LocalDateTime.now()); // Date d'ajout automatique à la création
        }

        // Gestion des relations (épreuve et professeur)
        if (dto.getCodeEpreuve() != null) {
            Epreuve epreuve = epreuveRepository.findByCodeEpreuve(dto.getCodeEpreuve())
                    .orElseThrow(() -> new ResourceNotFoundException("Epreuve non trouvée avec le code : " + dto.getCodeEpreuve()));
            correction.setEpreuve(epreuve);
        }
        if (dto.getIdProfesseur() != null) {
            Professeur professeur = professeurRepository.findById(dto.getIdProfesseur())
                    .orElseThrow(() -> new ResourceNotFoundException("Professeur non trouvé avec l'ID : " + dto.getIdProfesseur()));
            correction.setProfesseur(professeur);
        }

        return correction;
    }


    // --- CRUD Operations ---

    public List<CorrectionResponseDTO> getAllCorrections() {
        return correctionRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<CorrectionResponseDTO> getCorrectionById(Integer id) {
        return correctionRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<CorrectionResponseDTO> getCorrectionsByEpreuveCode(String codeEpreuve) {
        return correctionRepository.findByEpreuveCodeEpreuve(codeEpreuve).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CorrectionResponseDTO createCorrection(CorrectionRequestDTO correctionDTO,
                                                  MultipartFile documentFile,
                                                  MultipartFile videoFile) {
        Correction correction = convertToEntity(correctionDTO, Optional.empty());

        // Gestion des fichiers
        if (documentFile != null && !documentFile.isEmpty()) {
            try {
                String documentFileName = fileStorageService.storeFile(documentFile);
                correction.setCheminDocument(documentFileName);
            } catch (IOException e) {
                throw new RuntimeException("Échec du stockage du fichier document de correction", e);
            }
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
                String videoFileName = fileStorageService.storeFile(videoFile);
                correction.setCheminVideo(videoFileName);
            } catch (IOException e) {
                throw new RuntimeException("Échec du stockage du fichier vidéo de correction", e);
            }
        }

        Correction savedCorrection = correctionRepository.save(correction);
        return convertToDto(savedCorrection);
    }

    @Transactional
    public Optional<CorrectionResponseDTO> updateCorrection(Integer id,
                                                            CorrectionRequestDTO correctionDTO,
                                                            MultipartFile newDocumentFile,
                                                            MultipartFile newVideoFile) {
        return correctionRepository.findById(id).map(existingCorrection -> {
            // Supprimer les anciens fichiers si de nouveaux sont fournis
            if (newDocumentFile != null && !newDocumentFile.isEmpty() && existingCorrection.getCheminDocument() != null) {
                fileStorageService.deleteFile(existingCorrection.getCheminDocument());
            }
            if (newVideoFile != null && !newVideoFile.isEmpty() && existingCorrection.getCheminVideo() != null) {
                fileStorageService.deleteFile(existingCorrection.getCheminVideo());
            }

            // Mettre à jour l'entité avec les nouvelles données du DTO
            Correction updatedCorrection = convertToEntity(correctionDTO, Optional.of(existingCorrection));

            // Stocker les nouveaux fichiers
            if (newDocumentFile != null && !newDocumentFile.isEmpty()) {
                try {
                    String documentFileName = fileStorageService.storeFile(newDocumentFile);
                    updatedCorrection.setCheminDocument(documentFileName);
                } catch (IOException e) {
                    throw new RuntimeException("Échec du stockage du nouveau fichier document de correction", e);
                }
            }
            if (newVideoFile != null && !newVideoFile.isEmpty()) {
                try {
                    String videoFileName = fileStorageService.storeFile(newVideoFile);
                    updatedCorrection.setCheminVideo(videoFileName);
                } catch (IOException e) {
                    throw new RuntimeException("Échec du stockage du nouveau fichier vidéo de correction", e);
                }
            }

            return convertToDto(correctionRepository.save(updatedCorrection));
        });
    }

    @Transactional
    public boolean deleteCorrection(Integer id) {
        return correctionRepository.findById(id).map(correction -> {
            // Supprimer les fichiers associés avant de supprimer l'entité
            if (correction.getCheminDocument() != null) {
                fileStorageService.deleteFile(correction.getCheminDocument());
            }
            if (correction.getCheminVideo() != null) {
                fileStorageService.deleteFile(correction.getCheminVideo());
            }
            correctionRepository.delete(correction);
            return true;
        }).orElse(false);
    }

    // --- Méthodes pour le téléchargement de fichiers (appelées par le contrôleur) ---
    public Resource loadCorrectionFileAsResource(String fileName) throws MalformedURLException {
        return fileStorageService.loadFileAsResource(fileName);
    }

    public String getCorrectionFileContentType(String fileName) {
        return fileStorageService.getFileContentType(fileName);
    }

    public long countAll() {
        return correctionRepository.count();
    }
}