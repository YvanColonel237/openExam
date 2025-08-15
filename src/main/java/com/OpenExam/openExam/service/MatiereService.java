// Dans com.OpenExam.openExam.service/MatiereService.java

package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.MatiereRequestDTO;
import com.OpenExam.openExam.dto.MatiereResponseDTO;
import com.OpenExam.openExam.dto.NiveauSimpleDTO;
import com.OpenExam.openExam.modeles.Matiere;
import com.OpenExam.openExam.modeles.Niveau;
import com.OpenExam.openExam.repository.MatiereRepository;
import com.OpenExam.openExam.repository.NiveauRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MatiereService {

    private final MatiereRepository matiereRepository;
    private final NiveauRepository niveauRepository;

    public MatiereService(MatiereRepository matiereRepository, NiveauRepository niveauRepository) {
        this.matiereRepository = matiereRepository;
        this.niveauRepository = niveauRepository;
    }

    // --- Méthodes de conversion DTO-Entité ---

    private NiveauSimpleDTO convertNiveauToSimpleDto(Niveau niveau) {
        if (niveau == null) {
            return null;
        }
        NiveauSimpleDTO dto = new NiveauSimpleDTO();
        dto.setIdNiveau(niveau.getIdNiveau());
        dto.setNomNiveau(niveau.getNomNiveau());
        return dto;
    }

    /**
     * Convertit une entité Matiere en son DTO complet (MatiereResponseDTO).
     */
    private MatiereResponseDTO convertToDto(Matiere matiere) {
        MatiereResponseDTO dto = new MatiereResponseDTO();
        dto.setCodeMatiere(matiere.getCodeMatiere()); // <-- CHANGEMENT ICI : Utilise codeMatiere comme ID
        dto.setLibelleMatiere(matiere.getLibelleMatiere());

        if (matiere.getNiveau() != null) {
            dto.setNiveau(convertNiveauToSimpleDto(matiere.getNiveau()));
        }
        return dto;
    }

    /**
     * Convertit un MatiereRequestDTO en une entité Matiere.
     * Pour la création, codeMatiere sera défini ici.
     */
    private Matiere convertToEntity(MatiereRequestDTO dto) {
        Matiere matiere = new Matiere();
        matiere.setCodeMatiere(dto.getCodeMatiere()); // <-- IMPORTANT : Définir le codeMatiere du DTO
        matiere.setLibelleMatiere(dto.getLibelleMatiere());
        return matiere;
    }

    // --- Méthodes de Service CRUD ---

    @Transactional(readOnly = true)
    public List<MatiereResponseDTO> getAllMatieres() {
        return matiereRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère une Matière par son CODE (qui est l'ID) et la convertit en DTO.
     * @param code L'ID/Code de la Matière.
     * @return Un Optional contenant le MatiereResponseDTO si trouvé, vide sinon.
     */
    @Transactional(readOnly = true)
    public Optional<MatiereResponseDTO> getMatiereByCode(String code) { // <-- CHANGEMENT ICI : Prend un String
        return matiereRepository.findById(code) // <-- Utilise findById avec String
                .map(this::convertToDto);
    }

    /**
     * Crée une nouvelle Matière et l'associe à un Niveau.
     * @param matiereRequestDTO Le DTO contenant les informations de la Matière.
     * @param niveauId L'ID du Niveau auquel associer cette Matière.
     * @return La Matière créée en tant que DTO.
     * @throws RuntimeException si une Matière avec le même code ou libellé existe déjà,
     * ou si le Niveau spécifié est introuvable.
     */
    @Transactional
    public MatiereResponseDTO createMatiere(MatiereRequestDTO matiereRequestDTO, Integer niveauId) {
        // Valider l'unicité du codeMatiere avant de créer
        if (matiereRepository.findById(matiereRequestDTO.getCodeMatiere()).isPresent()) { // Utilise findById car c'est l'ID
            throw new RuntimeException("Une matière avec le code '" + matiereRequestDTO.getCodeMatiere() + "' existe déjà.");
        }
        // Valider l'unicité du libelleMatiere
        if (matiereRepository.findByLibelleMatiere(matiereRequestDTO.getLibelleMatiere()).isPresent()) {
            throw new RuntimeException("Une matière avec le libellé '" + matiereRequestDTO.getLibelleMatiere() + "' existe déjà.");
        }

        Matiere matiere = convertToEntity(matiereRequestDTO); // CodeMatiere est défini ici

        // Associer le Niveau
        if (niveauId != null) {
            Niveau niveau = niveauRepository.findById(niveauId)
                    .orElseThrow(() -> new IllegalArgumentException("Niveau avec l'ID " + niveauId + " introuvable."));
            matiere.setNiveau(niveau);
            // Assurez-vous que Niveau.addMatiere existe et est appelé pour la bidirectionnalité
            // Ceci est géré si vous avez implémenté addMatiere dans Niveau.java comme suggéré
            // niveau.addMatiere(matiere);
        } else {
            throw new IllegalArgumentException("L'ID du Niveau est requis pour créer une Matière.");
        }

        Matiere savedMatiere = matiereRepository.save(matiere);
        return convertToDto(savedMatiere);
    }

    /**
     * Met à jour une Matière existante identifiée par son CODE.
     * @param code L'ID/Code de la Matière à mettre à jour.
     * @param matiereRequestDTO Le DTO contenant les informations mises à jour.
     * @param niveauId Le nouvel ID du Niveau auquel associer cette Matière (peut être le même).
     * @return La Matière mise à jour en tant que DTO, ou Optional.empty() si non trouvée.
     * @throws RuntimeException si le code/libellé mis à jour entre en conflit avec une autre Matière existante,
     * ou si le nouveau Niveau spécifié est introuvable.
     */
    @Transactional
    public Optional<MatiereResponseDTO> updateMatiere(String code, MatiereRequestDTO matiereRequestDTO, Integer niveauId) { // <-- CHANGEMENT ICI : Prend String code
        return matiereRepository.findById(code) // <-- Utilise findById avec String
                .map(existingMatiere -> {

                    // Si vous voulez pouvoir changer le code, il faut le gérer comme une recréation/suppression.
                    // Ici, on va s'assurer que si le code dans le DTO est différent, il y a un problème ou c'est une erreur de design.
                    if (!existingMatiere.getCodeMatiere().equals(matiereRequestDTO.getCodeMatiere())) {
                        // Si le code change, et que le nouveau code existe déjà pour une autre matière
                        if (matiereRepository.findById(matiereRequestDTO.getCodeMatiere()).isPresent() &&
                                !matiereRequestDTO.getCodeMatiere().equals(code)) { // S'assurer que ce n'est pas la matière elle-même
                            throw new RuntimeException("Une autre matière avec le code '" + matiereRequestDTO.getCodeMatiere() + "' existe déjà.");
                        }
                        // Gérer le changement de clé primaire si nécessaire. Pour l'instant, on part du principe que l'ID n'est pas censé changer.
                        // Si l'ID peut changer, le save va créer une nouvelle entrée et ne pas modifier l'ancienne.
                        // La solution serait de delete l'ancienne et create la nouvelle, mais c'est complexe.
                        // Pour l'instant, je vais empêcher le changement d'ID ici ou l'ignorer.
                        // On va partir du principe que le code dans le DTO DOIT être le même que le code dans l'URL pour la mise à jour.
                        if (!matiereRequestDTO.getCodeMatiere().equals(code)) {
                            throw new IllegalArgumentException("Le code de la matière dans le corps de la requête ne peut pas être différent de l'ID dans l'URL pour une mise à jour.");
                        }
                    }

                    // Mettre à jour le libelleMatiere
                    if (!existingMatiere.getLibelleMatiere().equals(matiereRequestDTO.getLibelleMatiere())) {
                        if (matiereRepository.findByLibelleMatiere(matiereRequestDTO.getLibelleMatiere()).isPresent() &&
                                !matiereRequestDTO.getLibelleMatiere().equals(existingMatiere.getLibelleMatiere())) { // S'assurer que ce n'est pas la matière elle-même
                            throw new RuntimeException("Une autre matière avec le libellé '" + matiereRequestDTO.getLibelleMatiere() + "' existe déjà.");
                        }
                        existingMatiere.setLibelleMatiere(matiereRequestDTO.getLibelleMatiere());
                    }


                    // Mettre à jour l'association de Niveau
                    if (niveauId != null) {
                        Niveau newNiveau = niveauRepository.findById(niveauId)
                                .orElseThrow(() -> new IllegalArgumentException("Niveau avec l'ID " + niveauId + " introuvable pour la mise à jour."));

                        // Si le niveau change, désassocier de l'ancien niveau
                        if (existingMatiere.getNiveau() != null && !existingMatiere.getNiveau().equals(newNiveau)) {
                            existingMatiere.getNiveau().removeMatiere(existingMatiere);
                        }
                        existingMatiere.setNiveau(newNiveau);
                        newNiveau.addMatiere(existingMatiere);
                    } else {
                        // Si niveauId est null, on pourrait vouloir dissocier la matière de son niveau.
                        // Si une matière doit toujours avoir un niveau, alors lancez une erreur.
                        throw new IllegalArgumentException("L'ID du Niveau ne peut pas être null lors de la mise à jour.");
                    }

                    Matiere updatedMatiere = matiereRepository.save(existingMatiere);
                    return convertToDto(updatedMatiere);
                });
    }

    /**
     * Supprime une Matière par son CODE (qui est l'ID).
     * @param code L'ID/Code de la Matière à supprimer.
     * @return true si la Matière a été supprimée, false sinon.
     */
    @Transactional
    public boolean deleteMatiere(String code) { // <-- CHANGEMENT ICI : Prend String code
        Optional<Matiere> matiereOptional = matiereRepository.findById(code); // <-- Utilise findById avec String
        if (matiereOptional.isPresent()) {
            Matiere matiereToDelete = matiereOptional.get();

            // Gérer la bidirectionnalité : retirer la Matiere du Niveau associé avant suppression
            if (matiereToDelete.getNiveau() != null) {
                matiereToDelete.getNiveau().removeMatiere(matiereToDelete);
            }

            matiereRepository.deleteById(code); // <-- Utilise deleteById avec String
            return true;
        }
        return false;
    }
}