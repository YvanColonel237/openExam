package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.AdministrateurRequestDTO;
import com.OpenExam.openExam.dto.AdministrateurResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException; // Assurez-vous d'avoir cette classe d'exception
import com.OpenExam.openExam.modeles.Administrateur;
import com.OpenExam.openExam.modeles.Utilisateur;
import com.OpenExam.openExam.repository.AdministrateurRepository; // Assurez-vous d'avoir ce repository
import com.OpenExam.openExam.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdministrateurService {

    private final AdministrateurRepository administrateurRepository;
    private final UtilisateurRepository utilisateurRepository;

    public AdministrateurService(AdministrateurRepository administrateurRepository, UtilisateurRepository utilisateurRepository) {
        this.administrateurRepository = administrateurRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // --- Méthodes de conversion Entité <-> DTO ---

    private AdministrateurResponseDTO convertToDto(Administrateur administrateur) {
        if (administrateur == null) {
            return null;
        }
        AdministrateurResponseDTO dto = new AdministrateurResponseDTO();
        dto.setIdAdmin(administrateur.getIdAdmin());
        dto.setNomAdministrateur(administrateur.getNomAdministrateur());
        dto.setCodeEtablissement(administrateur.getCodeEtablissement());

        // Remplir les informations de l'Utilisateur associé
        if (administrateur.getUtilisateur() != null) {
            Utilisateur utilisateur = administrateur.getUtilisateur();
            dto.setIdUtilisateur(utilisateur.getIdUtilisateur());
            dto.setEmailConnexion(utilisateur.getEmailConnexion());
            dto.setTypeUtilisateur(utilisateur.getTypeUtilisateur());
            dto.setDateCreation(utilisateur.getDateCreation());
        }
        return dto;
    }

    private Administrateur updateAdministrateurEntity(Administrateur existingAdministrateur, AdministrateurRequestDTO requestDTO) {
        if (requestDTO.getNomAdministrateur() != null) {
            existingAdministrateur.setNomAdministrateur(requestDTO.getNomAdministrateur());
        }
        if (requestDTO.getCodeEtablissement() != null) {
            existingAdministrateur.setCodeEtablissement(requestDTO.getCodeEtablissement());
        }
        return existingAdministrateur;
    }

    // --- Opérations de Service ---

    public List<AdministrateurResponseDTO> getAllAdministrateurs() {
        return administrateurRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<AdministrateurResponseDTO> getAdministrateurById(Integer id) {
        return administrateurRepository.findById(id)
                .map(this::convertToDto);
    }

    // Méthode pour obtenir le profil de l'administrateur actuellement authentifié
    public Optional<AdministrateurResponseDTO> getAdministrateurProfileByEmail(String userEmail) {
        return utilisateurRepository.findByEmailConnexion(userEmail)
                .flatMap(utilisateur -> administrateurRepository.findByUtilisateur(utilisateur)) // Nécessite findByUtilisateur dans AdministrateurRepository
                .map(this::convertToDto);
    }

    @Transactional
    public Optional<AdministrateurResponseDTO> updateAdministrateur(Integer id, AdministrateurRequestDTO requestDTO) {
        return administrateurRepository.findById(id).map(existingAdministrateur -> {
            Administrateur updatedAdministrateur = updateAdministrateurEntity(existingAdministrateur, requestDTO);
            return convertToDto(administrateurRepository.save(updatedAdministrateur));
        });
    }

    // Méthode pour un administrateur de mettre à jour son propre profil
    @Transactional
    public Optional<AdministrateurResponseDTO> updateSelfAdministrateurProfile(String userEmail, AdministrateurRequestDTO requestDTO) {
        return utilisateurRepository.findByEmailConnexion(userEmail)
                .flatMap(utilisateur -> administrateurRepository.findByUtilisateur(utilisateur))
                .map(existingAdministrateur -> {
                    Administrateur updatedAdministrateur = updateAdministrateurEntity(existingAdministrateur, requestDTO);
                    return convertToDto(administrateurRepository.save(updatedAdministrateur));
                });
    }

    @Transactional
    public boolean deleteAdministrateur(Integer id) {
        return administrateurRepository.findById(id).map(administrateur -> {
            // ATTENTION: La suppression d'un administrateur doit être gérée avec EXTRÊME prudence.
            // Assurez-vous de ne pas supprimer le SEUL administrateur, car cela pourrait verrouiller le système.
            // Une vérification du nombre d'administrateurs restants serait judicieuse ici.
            // Pour l'instant, la suppression est directe.
            administrateurRepository.delete(administrateur);
            return true;
        }).orElse(false);
    }

    public long countAll() {
        return administrateurRepository.count();
    }
}