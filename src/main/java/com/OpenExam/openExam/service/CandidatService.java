package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.CandidatRequestDTO;
import com.OpenExam.openExam.dto.CandidatResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.modeles.Candidat;
import com.OpenExam.openExam.modeles.Epreuve;
import com.OpenExam.openExam.modeles.Utilisateur;
import com.OpenExam.openExam.repository.CandidatRepository;
import com.OpenExam.openExam.repository.EpreuveRepository; // Importez le repository d'épreuve
import com.OpenExam.openExam.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set; // Importez la classe Set
import java.util.stream.Collectors;

@Service
public class CandidatService {

    private final CandidatRepository candidatRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EpreuveRepository epreuveRepository; // Déclaration du EpreuveRepository

    public CandidatService(CandidatRepository candidatRepository, UtilisateurRepository utilisateurRepository, EpreuveRepository epreuveRepository) {
        this.candidatRepository = candidatRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.epreuveRepository = epreuveRepository; // Injection de dépendance
    }

    // --- Méthodes de conversion Entité <-> DTO (sans changement) ---
    // ... (votre code existant)

    private CandidatResponseDTO convertToDto(Candidat candidat) {
        if (candidat == null) {
            return null;
        }
        CandidatResponseDTO dto = new CandidatResponseDTO();
        dto.setIdCandidat(candidat.getIdCandidat());
        dto.setDateInscription(candidat.getDateInscription());
        dto.setStatutCandidat(candidat.getStatutCandidat());

        if (candidat.getUtilisateur() != null) {
            Utilisateur utilisateur = candidat.getUtilisateur();
            dto.setIdUtilisateur(utilisateur.getIdUtilisateur());
            dto.setEmailConnexion(utilisateur.getEmailConnexion());
            dto.setTypeUtilisateur(utilisateur.getTypeUtilisateur());
            dto.setDateCreation(utilisateur.getDateCreation());
        }
        return dto;
    }

    private Candidat updateCandidatEntity(Candidat existingCandidat, CandidatRequestDTO requestDTO) {
        if (requestDTO.getDateInscription() != null) {
            existingCandidat.setDateInscription(requestDTO.getDateInscription());
        }
        if (requestDTO.getStatutCandidat() != null) {
            existingCandidat.setStatutCandidat(requestDTO.getStatutCandidat());
        }
        return existingCandidat;
    }

    // --- Opérations de Service (avec les nouvelles méthodes) ---

    public List<CandidatResponseDTO> getAllCandidats() {
        return candidatRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<CandidatResponseDTO> getCandidatById(Integer id) {
        return candidatRepository.findById(id)
                .map(this::convertToDto);
    }

    public Optional<CandidatResponseDTO> getCandidatProfileByEmail(String userEmail) {
        return utilisateurRepository.findByEmailConnexion(userEmail)
                .flatMap(utilisateur -> candidatRepository.findByUtilisateur(utilisateur))
                .map(this::convertToDto);
    }

    @Transactional
    public Optional<CandidatResponseDTO> updateCandidat(Integer id, CandidatRequestDTO requestDTO) {
        return candidatRepository.findById(id).map(existingCandidat -> {
            Candidat updatedCandidat = updateCandidatEntity(existingCandidat, requestDTO);
            return convertToDto(candidatRepository.save(updatedCandidat));
        });
    }

    @Transactional
    public Optional<CandidatResponseDTO> updateSelfCandidatProfile(String userEmail, CandidatRequestDTO requestDTO) {
        return utilisateurRepository.findByEmailConnexion(userEmail)
                .flatMap(utilisateur -> candidatRepository.findByUtilisateur(utilisateur))
                .map(existingCandidat -> {
                    Candidat updatedCandidat = updateCandidatEntity(existingCandidat, requestDTO);
                    return convertToDto(candidatRepository.save(updatedCandidat));
                });
    }

    @Transactional
    public boolean deleteCandidat(Integer id) {
        return candidatRepository.findById(id).map(candidat -> {
            Utilisateur utilisateur = candidat.getUtilisateur();
            candidatRepository.delete(candidat);
            return true;
        }).orElse(false);
    }

    public long countAll() {
        return candidatRepository.count();
    }

    // --- NOUVELLES MÉTHODES POUR GÉRER LES FAVORIS ---

    // Méthode pour ajouter une épreuve aux favoris d'un candidat
    @Transactional
    public Optional<CandidatResponseDTO> addFavoriteEpreuve(Integer candidatId, String codeEpreuve) {
        Optional<Candidat> candidatOptional = candidatRepository.findById(candidatId);
        Optional<Epreuve> epreuveOptional = epreuveRepository.findById(codeEpreuve);

        if (candidatOptional.isPresent() && epreuveOptional.isPresent()) {
            Candidat candidat = candidatOptional.get();
            Epreuve epreuve = epreuveOptional.get();
            candidat.getEpreuvesFavorites().add(epreuve);
            return Optional.of(convertToDto(candidatRepository.save(candidat)));
        }
        return Optional.empty();
    }

    // Méthode pour retirer une épreuve des favoris d'un candidat
    @Transactional
    public Optional<CandidatResponseDTO> removeFavoriteEpreuve(Integer candidatId, String codeEpreuve) {
        Optional<Candidat> candidatOptional = candidatRepository.findById(candidatId);
        Optional<Epreuve> epreuveOptional = epreuveRepository.findById(codeEpreuve);

        if (candidatOptional.isPresent() && epreuveOptional.isPresent()) {
            Candidat candidat = candidatOptional.get();
            Epreuve epreuve = epreuveOptional.get();
            candidat.getEpreuvesFavorites().remove(epreuve);
            return Optional.of(convertToDto(candidatRepository.save(candidat)));
        }
        return Optional.empty();
    }

    // Méthode pour récupérer les épreuves favorites d'un candidat
    @Transactional
    public Set<Epreuve> getFavoriteEpreuves(Integer candidatId) {
        // Chargement du candidat et de ses favoris via l'EntityGraph
        Optional<Candidat> candidat = candidatRepository.findByIdWithFavorites(candidatId);
        return candidat.map(Candidat::getEpreuvesFavorites).orElse(null);
    }
}