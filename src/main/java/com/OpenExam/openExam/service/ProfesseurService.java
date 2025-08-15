package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.ProfesseurRequestDTO;
import com.OpenExam.openExam.dto.ProfesseurResponseDTO;
import com.OpenExam.openExam.dto.ProfesseurCreateRequestDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.modeles.Professeur;
import com.OpenExam.openExam.modeles.Utilisateur;
import com.OpenExam.openExam.repository.ProfesseurRepository;
import com.OpenExam.openExam.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProfesseurService {

    private final ProfesseurRepository professeurRepository;
    private final UtilisateurRepository utilisateurRepository;
    // Pensez à injecter un PasswordEncoder si ce n'est pas déjà fait
    // private final PasswordEncoder passwordEncoder;

    public ProfesseurService(ProfesseurRepository professeurRepository, UtilisateurRepository utilisateurRepository) {
        this.professeurRepository = professeurRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // --- Méthodes de conversion Entité <-> DTO ---

    private ProfesseurResponseDTO convertToDto(Professeur professeur) {
        if (professeur == null) {
            return null;
        }
        ProfesseurResponseDTO dto = new ProfesseurResponseDTO();
        dto.setIdProfesseur(professeur.getIdProfesseur());
        dto.setSpecialiteProfesseur(professeur.getSpecialiteProfesseur());
        dto.setBiographieProfesseur(professeur.getBiographieProfesseur());
        dto.setStatutProfesseur(professeur.getStatutProfesseur());

        if (professeur.getUtilisateur() != null) {
            Utilisateur utilisateur = professeur.getUtilisateur();
            dto.setIdUtilisateur(utilisateur.getIdUtilisateur());
            dto.setEmailConnexion(utilisateur.getEmailConnexion());
            dto.setTypeUtilisateur(utilisateur.getTypeUtilisateur());

        }
        return dto;
    }

    private Professeur updateProfesseurEntity(Professeur existingProfesseur, ProfesseurRequestDTO requestDTO) {
        if (requestDTO.getSpecialiteProfesseur() != null) {
            existingProfesseur.setSpecialiteProfesseur(requestDTO.getSpecialiteProfesseur());
        }
        if (requestDTO.getBiographieProfesseur() != null) {
            existingProfesseur.setBiographieProfesseur(requestDTO.getBiographieProfesseur());
        }
        if (requestDTO.getStatutProfesseur() != null) {
            existingProfesseur.setStatutProfesseur(requestDTO.getStatutProfesseur());
        }
        return existingProfesseur;
    }

    // --- Opérations de Service ---

    public List<ProfesseurResponseDTO> getAllProfesseurs() {
        return professeurRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<ProfesseurResponseDTO> getProfesseurById(Integer id) {
        return professeurRepository.findById(id)
                .map(this::convertToDto);
    }

    @Transactional
    public ProfesseurResponseDTO createProfesseur(ProfesseurCreateRequestDTO createRequestDTO) {
        // 1. Vérifier si l'utilisateur avec cet email existe déjà
        if (utilisateurRepository.findByEmailConnexion(createRequestDTO.getEmail()).isPresent()) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà.");
        }

        // 2. Créer l'utilisateur
        Utilisateur nouvelUtilisateur = new Utilisateur();
        nouvelUtilisateur.setEmailConnexion(createRequestDTO.getEmail());
        // Définir un mot de passe temporaire ou par défaut (Pensez à le hasher !)
        // nouvelUtilisateur.setMotDePasse(passwordEncoder.encode("password_par_defaut"));
        nouvelUtilisateur.setMotDePasse("password_par_defaut"); // Placeholder
        nouvelUtilisateur.setTypeUtilisateur("PROFESSEUR");
        Utilisateur utilisateurSauvegarde = utilisateurRepository.save(nouvelUtilisateur);

        // 3. Créer le professeur et le lier à l'utilisateur
        Professeur nouveauProfesseur = new Professeur();
        nouveauProfesseur.setUtilisateur(utilisateurSauvegarde);
        nouveauProfesseur.setSpecialiteProfesseur(createRequestDTO.getSpecialiteProfesseur());
        nouveauProfesseur.setBiographieProfesseur(createRequestDTO.getBiographieProfesseur());
        nouveauProfesseur.setStatutProfesseur(createRequestDTO.getStatutProfesseur());

        Professeur professeurSauvegarde = professeurRepository.save(nouveauProfesseur);

        return convertToDto(professeurSauvegarde);
    }


    public Optional<ProfesseurResponseDTO> getProfesseurProfileByEmail(String userEmail) {
        return utilisateurRepository.findByEmailConnexion(userEmail)
                .flatMap(utilisateur -> professeurRepository.findByUtilisateur(utilisateur))
                .map(this::convertToDto);
    }

    @Transactional
    public Optional<ProfesseurResponseDTO> updateProfesseur(Integer id, ProfesseurRequestDTO requestDTO) {
        return professeurRepository.findById(id).map(existingProfesseur -> {
            Professeur updatedProfesseur = updateProfesseurEntity(existingProfesseur, requestDTO);
            return convertToDto(professeurRepository.save(updatedProfesseur));
        });
    }

    @Transactional
    public Optional<ProfesseurResponseDTO> updateSelfProfesseurProfile(String userEmail, ProfesseurRequestDTO requestDTO) {
        return utilisateurRepository.findByEmailConnexion(userEmail)
                .flatMap(utilisateur -> professeurRepository.findByUtilisateur(utilisateur))
                .map(existingProfesseur -> {
                    Professeur updatedProfesseur = updateProfesseurEntity(existingProfesseur, requestDTO);
                    return convertToDto(professeurRepository.save(updatedProfesseur));
                });
    }

    @Transactional
    public boolean deleteProfesseur(Integer id) {
        return professeurRepository.findById(id).map(professeur -> {
            professeurRepository.delete(professeur);
            return true;
        }).orElse(false);
    }

    public long countAll() {
        return professeurRepository.count();
    }
}