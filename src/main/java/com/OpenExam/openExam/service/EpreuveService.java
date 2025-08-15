package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.EpreuveRequestDTO;
import com.OpenExam.openExam.dto.EpreuveResponseDTO;
import com.OpenExam.openExam.modeles.*;
import com.OpenExam.openExam.repository.*;
import lombok.SneakyThrows;
import org.hibernate.HibernateException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.hibernate.Hibernate;
import org.springframework.core.io.Resource;
import com.OpenExam.openExam.exception.ResourceNotFoundException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EpreuveService {

    private final EpreuveRepository epreuveRepository;
    private final ExamenRepository examenRepository;
    private final MatiereRepository matiereRepository;
    private final FiliereRepository filiereRepository;
    private final NiveauRepository niveauRepository;
    private final ProfesseurRepository professeurRepository;
    public final FileStorageService fileStorageService;

    public EpreuveService(EpreuveRepository epreuveRepository,
                          ExamenRepository examenRepository,
                          MatiereRepository matiereRepository,
                          FiliereRepository filiereRepository,
                          NiveauRepository niveauRepository,
                          ProfesseurRepository professeurRepository,
                          FileStorageService fileStorageService) {
        this.epreuveRepository = epreuveRepository;
        this.examenRepository = examenRepository;
        this.matiereRepository = matiereRepository;
        this.filiereRepository = filiereRepository;
        this.niveauRepository = niveauRepository;
        this.professeurRepository = professeurRepository;
        this.fileStorageService = fileStorageService;
    }

    private EpreuveResponseDTO convertToDto(Epreuve epreuve) throws HibernateException {
        EpreuveResponseDTO dto = new EpreuveResponseDTO();
        dto.setCodeEpreuve(epreuve.getCodeEpreuve());
        dto.setLibelleEpreuve(epreuve.getLibelleEpreuve());
        dto.setCreditEpreuve(epreuve.getCreditEpreuve());
        dto.setAnneeEpreuve(epreuve.getAnneeEpreuve());
        dto.setDureeEpreuve(epreuve.getDureeEpreuve());
        dto.setCheminFichier(epreuve.getCheminFichier());
        dto.setNombreTelechargements(epreuve.getNombreTelechargements());
        dto.setDateAjout(epreuve.getDateAjout());

        if (epreuve.getExamen() != null) {
            Hibernate.initialize(epreuve.getExamen());
            dto.setIdExamen(epreuve.getExamen().getIdExamen());
            dto.setLibelleExamen(epreuve.getExamen().getLibelleExamen());
        }
        if (epreuve.getMatiere() != null) {
            Hibernate.initialize(epreuve.getMatiere());
            dto.setCodeMatiere(epreuve.getMatiere().getCodeMatiere());
            dto.setLibelleMatiere(epreuve.getMatiere().getLibelleMatiere());
        }
        if (epreuve.getFiliere() != null) {
            Hibernate.initialize(epreuve.getFiliere());
            dto.setIdFiliere(epreuve.getFiliere().getIdFiliere());
            dto.setLibelleFiliere(epreuve.getFiliere().getNomFiliere());
        }
        if (epreuve.getNiveau() != null) {
            Hibernate.initialize(epreuve.getNiveau());
            dto.setIdNiveau(epreuve.getNiveau().getIdNiveau());
            dto.setNomNiveau(epreuve.getNiveau().getNomNiveau());
        }
        if (epreuve.getProfesseur() != null) {
            Hibernate.initialize(epreuve.getProfesseur());
            dto.setIdProfesseur(epreuve.getProfesseur().getIdProfesseur());
        }
        return dto;
    }

    private void mapRequestToEntity(EpreuveRequestDTO requestDto, Epreuve epreuve) {
        epreuve.setLibelleEpreuve(requestDto.getLibelleEpreuve());
        epreuve.setCreditEpreuve(requestDto.getCreditEpreuve());
        epreuve.setAnneeEpreuve(requestDto.getAnneeEpreuve());
        epreuve.setDureeEpreuve(requestDto.getDureeEpreuve());
        epreuve.setCheminFichier(requestDto.getCheminFichier());
    }

    @SneakyThrows
    @Transactional(readOnly = true)
    public List<EpreuveResponseDTO> getAllEpreuves() {
        return epreuveRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère une épreuve par son code et la retourne sous forme de DTO.
     * @param code Le code de l'épreuve.
     * @return Un Optional contenant le DTO de l'épreuve.
     */
    public Optional<EpreuveResponseDTO> getEpreuveByCode(String code) {
        return epreuveRepository.findById(code)
                .map(this::convertToDto);
    }

    /**
     * NOUVELLE MÉTHODE: Récupère l'entité Epreuve par son code.
     * Utile pour les actions nécessitant l'accès direct aux propriétés de l'entité.
     * @param codeEpreuve Le code de l'épreuve à récupérer.
     * @return L'entité Epreuve.
     * @throws ResourceNotFoundException si l'épreuve n'existe pas.
     */
    public Epreuve getEpreuveEntityByCode(String codeEpreuve) {
        return epreuveRepository.findById(codeEpreuve)
                .orElseThrow(() -> new ResourceNotFoundException("Epreuve non trouvée avec le code : " + codeEpreuve));
    }


    @Transactional
    public EpreuveResponseDTO createEpreuve(EpreuveRequestDTO requestDto, MultipartFile file) {
        if (epreuveRepository.existsById(requestDto.getCodeEpreuve())) {
            throw new IllegalArgumentException("Une épreuve avec le code '" + requestDto.getCodeEpreuve() + "' existe déjà.");
        }

        Epreuve epreuve = new Epreuve();
        epreuve.setCodeEpreuve(requestDto.getCodeEpreuve());
        mapRequestToEntity(requestDto, epreuve);
        epreuve.setDateAjout(LocalDateTime.now());
        epreuve.setNombreTelechargements(0);

        associateExamen(requestDto.getIdExamen(), epreuve);
        associateMatiere(requestDto.getCodeMatiere(), epreuve);
        associateFiliere(requestDto.getIdFiliere(), epreuve);
        associateNiveau(requestDto.getIdNiveau(), epreuve);
        associateProfesseur(requestDto.getIdProfesseur(), epreuve);

        if (file != null && !file.isEmpty()) {
            try {
                String fileName = fileStorageService.storeFile(file);
                epreuve.setCheminFichier(fileName);
            } catch (IOException ex) {
                throw new RuntimeException("Impossible de stocker le fichier de l'épreuve.", ex);
            }
        }

        Epreuve savedEpreuve = epreuveRepository.save(epreuve);
        return convertToDto(savedEpreuve);
    }

    @Transactional
    public EpreuveResponseDTO updateEpreuve(String code, EpreuveRequestDTO requestDto, MultipartFile newFile) {
        Epreuve existingEpreuve = epreuveRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Épreuve avec le code '" + code + "' introuvable."));
        mapRequestToEntity(requestDto, existingEpreuve);
        associateExamen(requestDto.getIdExamen(), existingEpreuve);
        associateMatiere(requestDto.getCodeMatiere(), existingEpreuve);
        associateFiliere(requestDto.getIdFiliere(), existingEpreuve);
        associateNiveau(requestDto.getIdNiveau(), existingEpreuve);
        associateProfesseur(requestDto.getIdProfesseur(), existingEpreuve);

        if (newFile != null && !newFile.isEmpty()) {
            if (existingEpreuve.getCheminFichier() != null && !existingEpreuve.getCheminFichier().isEmpty()) {
                fileStorageService.deleteFile(existingEpreuve.getCheminFichier());
            }
            try {
                String fileName = fileStorageService.storeFile(newFile);
                existingEpreuve.setCheminFichier(fileName);
            } catch (IOException ex) {
                throw new RuntimeException("Impossible de stocker le nouveau fichier de l'épreuve.", ex);
            }
        } else if (requestDto.getCheminFichier() == null || requestDto.getCheminFichier().isEmpty()) {
            if (existingEpreuve.getCheminFichier() != null && !existingEpreuve.getCheminFichier().isEmpty()) {
                fileStorageService.deleteFile(existingEpreuve.getCheminFichier());
                existingEpreuve.setCheminFichier(null);
            }
        }
        Epreuve updatedEpreuve = epreuveRepository.save(existingEpreuve);
        return convertToDto(updatedEpreuve);
    }

    @Transactional
    public boolean deleteEpreuve(String code) {
        return epreuveRepository.findById(code).map(epreuve -> {
            if (epreuve.getCheminFichier() != null && !epreuve.getCheminFichier().isEmpty()) {
                fileStorageService.deleteFile(epreuve.getCheminFichier());
            }
            epreuveRepository.delete(epreuve);
            return true;
        }).orElse(false);
    }

    @Transactional
    public Optional<EpreuveResponseDTO> incrementDownloadCount(String codeEpreuve) {
        return epreuveRepository.findById(codeEpreuve)
                .map(epreuve -> {
                    epreuve.setNombreTelechargements(epreuve.getNombreTelechargements() + 1);
                    return convertToDto(epreuveRepository.save(epreuve));
                });
    }

    @Transactional(readOnly = true)
    public List<EpreuveResponseDTO> getEpreuvesByFilters(Integer annee, Integer idExamen,
                                                         String codeMatiere, Integer idFiliere,
                                                         Integer idNiveau, String searchTerm) {
        List<Epreuve> epreuves = epreuveRepository.findEpreuvesByFilters(
                annee, idExamen, codeMatiere, idFiliere, idNiveau, searchTerm
        );
        return epreuves.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Resource loadEpreuveFileAsResource(String fileName) throws MalformedURLException {
        return fileStorageService.loadFileAsResource(fileName);
    }

    public String getEpreuveFileContentType(String fileName) {
        return fileStorageService.getFileContentType(fileName);
    }

    public long countAll() {
        return epreuveRepository.count();
    }

    private void associateExamen(Integer idExamen, Epreuve epreuve) {
        if (idExamen != null) {
            Examen examen = examenRepository.findById(idExamen)
                    .orElseThrow(() -> new IllegalArgumentException("Examen avec ID " + idExamen + " introuvable."));
            epreuve.setExamen(examen);
        } else {
            epreuve.setExamen(null);
        }
    }

    private void associateMatiere(String codeMatiere, Epreuve epreuve) {
        if (codeMatiere != null) {
            Matiere matiere = matiereRepository.findById(codeMatiere)
                    .orElseThrow(() -> new IllegalArgumentException("Matiere avec code " + codeMatiere + " introuvable."));
            epreuve.setMatiere(matiere);
        } else {
            epreuve.setMatiere(null);
        }
    }

    private void associateFiliere(Integer idFiliere, Epreuve epreuve) {
        if (idFiliere != null) {
            Filiere filiere = filiereRepository.findById(idFiliere)
                    .orElseThrow(() -> new IllegalArgumentException("Filiere avec ID " + idFiliere + " introuvable."));
            epreuve.setFiliere(filiere);
        } else {
            epreuve.setFiliere(null);
        }
    }

    private void associateNiveau(Integer idNiveau, Epreuve epreuve) {
        if (idNiveau != null) {
            Niveau niveau = niveauRepository.findById(idNiveau)
                    .orElseThrow(() -> new IllegalArgumentException("Niveau avec ID " + idNiveau + " introuvable."));
            epreuve.setNiveau(niveau);
        } else {
            epreuve.setNiveau(null);
        }
    }

    private void associateProfesseur(Integer idProfesseur, Epreuve epreuve) {
        if (idProfesseur != null) {
            Professeur professeur = professeurRepository.findById(idProfesseur)
                    .orElseThrow(() -> new IllegalArgumentException("Professeur avec ID " + idProfesseur + " introuvable."));
            epreuve.setProfesseur(professeur);
        } else {
            epreuve.setProfesseur(null);
        }
    }
}