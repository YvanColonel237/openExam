// Dans com.OpenExam.openExam.service/FiliereService.java

package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.FiliereRequestDTO;
import com.OpenExam.openExam.dto.FiliereResponseDTO;
import com.OpenExam.openExam.dto.NiveauSimpleDTO; // Pour le DTO simplifié de Niveau
import com.OpenExam.openExam.modeles.Filiere;
import com.OpenExam.openExam.modeles.Niveau;
import com.OpenExam.openExam.modeles.NiveauFiliere; // <-- NOUVEAU : Import de l'entité de jointure
import com.OpenExam.openExam.repository.FiliereRepository;
import com.OpenExam.openExam.repository.NiveauFiliereRepository; // <-- NOUVEAU : Repository pour NiveauFiliere
import com.OpenExam.openExam.repository.NiveauRepository; // Pour trouver les niveaux par leur ID

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FiliereService {

    private final FiliereRepository filiereRepository;
    private final NiveauRepository niveauRepository;
    private final NiveauFiliereRepository niveauFiliereRepository; // <-- NOUVEAU : Injection du repository

    public FiliereService(FiliereRepository filiereRepository, NiveauRepository niveauRepository, NiveauFiliereRepository niveauFiliereRepository) {
        this.filiereRepository = filiereRepository;
        this.niveauRepository = niveauRepository;
        this.niveauFiliereRepository = niveauFiliereRepository;
    }

    // --- Méthodes de conversion DTO-Entité ---

    /**
     * Convertit une entité Niveau en son DTO simple (NiveauSimpleDTO).
     * Utile pour imbriquer des infos de Niveau dans FiliereResponseDTO.
     */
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
     * Convertit une entité Filiere en son DTO complet (FiliereResponseDTO).
     */
    private FiliereResponseDTO convertToDto(Filiere filiere) {
        FiliereResponseDTO dto = new FiliereResponseDTO();
        dto.setIdFiliere(filiere.getIdFiliere());
        dto.setNomFiliere(filiere.getNomFiliere());
        dto.setCodeFiliere(filiere.getCodeFiliere());
        dto.setDescription(filiere.getDescription());
        dto.setNiveauEtudeSpecifique(filiere.getNiveauEtudeSpecifique());
        dto.setDepartement(filiere.getDepartement());

        // <-- CHANGEMENT ICI : Parcourt la collection niveauFilieres pour obtenir les Niveaux
        if (filiere.getNiveauFilieres() != null && !filiere.getNiveauFilieres().isEmpty()) {
            List<NiveauSimpleDTO> niveauDtos = filiere.getNiveauFilieres().stream()
                    .map(NiveauFiliere::getNiveau) // Obtient l'entité Niveau depuis NiveauFiliere
                    .map(this::convertNiveauToSimpleDto) // Convertit Niveau en NiveauSimpleDTO
                    .collect(Collectors.toList());
            dto.setNiveaux(niveauDtos);
        }
        return dto;
    }

    /**
     * Convertit un FiliereRequestDTO en une entité Filiere.
     * Les associations de niveaux ne sont PAS mappées ici.
     */
    private Filiere convertToEntity(FiliereRequestDTO dto) {
        Filiere filiere = new Filiere();
        filiere.setNomFiliere(dto.getNomFiliere());
        filiere.setCodeFiliere(dto.getCodeFiliere());
        filiere.setDescription(dto.getDescription());
        filiere.setNiveauEtudeSpecifique(dto.getNiveauEtudeSpecifique());
        filiere.setDepartement(dto.getDepartement());
        return filiere;
    }

    // --- Méthodes de Service CRUD ---

    @Transactional(readOnly = true)
    public List<FiliereResponseDTO> getAllFilieres() {
        return filiereRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<FiliereResponseDTO> getFiliereById(Integer id) {
        return filiereRepository.findById(id)
                .map(this::convertToDto);
    }

    /**
     * Crée une nouvelle Filiere et associe les Niveaux via NiveauFiliere.
     * @param filiereRequestDTO Le DTO contenant les informations de la Filiere.
     * @param niveauIds Un Set d'IDs de Niveaux à associer.
     * @return La Filiere créée en tant que DTO.
     * @throws RuntimeException en cas de conflit de nom/code ou ID de Niveau introuvable.
     */
    @Transactional
    public FiliereResponseDTO createFiliere(FiliereRequestDTO filiereRequestDTO, Set<Integer> niveauIds) {
        if (filiereRepository.findByNomFiliere(filiereRequestDTO.getNomFiliere()).isPresent()) {
            throw new RuntimeException("Une filière avec le nom '" + filiereRequestDTO.getNomFiliere() + "' existe déjà.");
        }
        if (filiereRepository.findByCodeFiliere(filiereRequestDTO.getCodeFiliere()).isPresent()) {
            throw new RuntimeException("Une filière avec le code '" + filiereRequestDTO.getCodeFiliere() + "' existe déjà.");
        }

        Filiere filiere = convertToEntity(filiereRequestDTO);
        Filiere savedFiliere = filiereRepository.save(filiere); // Sauvegarde d'abord la filière pour obtenir son ID

        // Gérer les associations avec les Niveaux via NiveauFiliere
        if (niveauIds != null && !niveauIds.isEmpty()) {
            niveauIds.forEach(niveauId -> {
                Niveau niveau = niveauRepository.findById(niveauId)
                        .orElseThrow(() -> new IllegalArgumentException("Niveau avec l'ID " + niveauId + " introuvable."));

                // Créer une nouvelle instance de NiveauFiliere
                NiveauFiliere niveauFiliere = new NiveauFiliere();
                niveauFiliere.setIdFiliere(savedFiliere.getIdFiliere()); // Définir l'ID de la Filiere
                niveauFiliere.setIdNiveau(niveau.getIdNiveau()); // Définir l'ID du Niveau
                niveauFiliere.setFiliere(savedFiliere); // Lier l'objet Filiere
                niveauFiliere.setNiveau(niveau); // Lier l'objet Niveau

                // Ajouter l'association bidirectionnelle
                savedFiliere.addNiveauFiliere(niveauFiliere);
                niveau.addNiveauFiliere(niveauFiliere); // Ajouter à la collection dans Niveau aussi

                niveauFiliereRepository.save(niveauFiliere); // Sauvegarder l'entité de jointure
            });
        }
        return convertToDto(savedFiliere);
    }

    /**
     * Met à jour une Filiere existante et ses associations avec les Niveaux.
     * @param id L'ID de la Filiere à mettre à jour.
     * @param filiereDetails Le DTO contenant les informations mises à jour.
     * @param niveauIds Un Set des nouveaux IDs de Niveaux à associer.
     * @return La Filiere mise à jour en tant que DTO.
     * @throws RuntimeException en cas de conflit de nom/code ou ID de Niveau introuvable.
     */
    @Transactional
    public Optional<FiliereResponseDTO> updateFiliere(Integer id, FiliereRequestDTO filiereDetails, Set<Integer> niveauIds) {
        return filiereRepository.findById(id)
                .map(existingFiliere -> {
                    // Mettre à jour les champs simples
                    if (!existingFiliere.getNomFiliere().equals(filiereDetails.getNomFiliere())) {
                        if (filiereRepository.findByNomFiliere(filiereDetails.getNomFiliere()).isPresent() &&
                                !filiereDetails.getNomFiliere().equals(existingFiliere.getNomFiliere())) {
                            throw new RuntimeException("Une autre filière avec le nom '" + filiereDetails.getNomFiliere() + "' existe déjà.");
                        }
                        existingFiliere.setNomFiliere(filiereDetails.getNomFiliere());
                    }
                    if (!existingFiliere.getCodeFiliere().equals(filiereDetails.getCodeFiliere())) {
                        if (filiereRepository.findByCodeFiliere(filiereDetails.getCodeFiliere()).isPresent() &&
                                !filiereDetails.getCodeFiliere().equals(existingFiliere.getCodeFiliere())) {
                            throw new RuntimeException("Une autre filière avec le code '" + filiereDetails.getCodeFiliere() + "' existe déjà.");
                        }
                        existingFiliere.setCodeFiliere(filiereDetails.getCodeFiliere());
                    }
                    existingFiliere.setDescription(filiereDetails.getDescription());
                    existingFiliere.setNiveauEtudeSpecifique(filiereDetails.getNiveauEtudeSpecifique());
                    existingFiliere.setDepartement(filiereDetails.getDepartement());

                    // Gérer les associations avec les Niveaux via NiveauFiliere
                    // 1. Supprimer les anciennes associations qui ne sont plus présentes dans niveauIds
                    existingFiliere.getNiveauFilieres().removeIf(niveauFiliere -> {
                        boolean shouldRemove = !niveauIds.contains(niveauFiliere.getNiveau().getIdNiveau());
                        if (shouldRemove) {
                            niveauFiliere.getNiveau().removeNiveauFiliere(niveauFiliere); // Gérer la bidirectionnalité inverse
                            niveauFiliereRepository.delete(niveauFiliere); // Supprimer l'entité de jointure
                        }
                        return shouldRemove;
                    });

                    // 2. Ajouter les nouvelles associations (celles qui ne sont pas déjà présentes)
                    Set<Integer> currentNiveauIds = existingFiliere.getNiveauFilieres().stream()
                            .map(nf -> nf.getNiveau().getIdNiveau())
                            .collect(Collectors.toSet());

                    if (niveauIds != null) {
                        niveauIds.forEach(newNiveauId -> {
                            if (!currentNiveauIds.contains(newNiveauId)) {
                                Niveau niveau = niveauRepository.findById(newNiveauId)
                                        .orElseThrow(() -> new IllegalArgumentException("Niveau avec l'ID " + newNiveauId + " introuvable."));

                                NiveauFiliere niveauFiliere = new NiveauFiliere();
                                niveauFiliere.setIdFiliere(existingFiliere.getIdFiliere());
                                niveauFiliere.setIdNiveau(niveau.getIdNiveau());
                                niveauFiliere.setFiliere(existingFiliere);
                                niveauFiliere.setNiveau(niveau);

                                existingFiliere.addNiveauFiliere(niveauFiliere);
                                niveau.addNiveauFiliere(niveauFiliere); // Ajouter à la collection dans Niveau aussi

                                niveauFiliereRepository.save(niveauFiliere);
                            }
                        });
                    }

                    Filiere updatedFiliere = filiereRepository.save(existingFiliere);
                    return convertToDto(updatedFiliere);
                });
    }

    /**
     * Supprime une Filiere et toutes ses associations NiveauFiliere grâce à orphanRemoval=true.
     * @param id L'ID de la Filiere à supprimer.
     * @return true si la Filiere a été supprimée, false sinon.
     */
    @Transactional
    public boolean deleteFiliere(Integer id) {
        Optional<Filiere> filiereOptional = filiereRepository.findById(id);
        if (filiereOptional.isPresent()) {
            Filiere filiereToDelete = filiereOptional.get();

            // Puisque CascadeType.ALL et orphanRemoval=true sont configurés sur @OneToMany,
            // la suppression de la Filiere entraînera la suppression de toutes les NiveauFiliere associées.
            // Nous devons juste nous assurer que la bidirectionnalité est correctement gérée du côté Niveau.
            // Pour chaque NiveauFiliere liée à cette filière, il faut retirer cette NiveauFiliere
            // de la collection niveauFilieres du Niveau correspondant AVANT la suppression.
            filiereToDelete.getNiveauFilieres().forEach(niveauFiliere -> {
                if (niveauFiliere.getNiveau() != null) {
                    niveauFiliere.getNiveau().removeNiveauFiliere(niveauFiliere);
                }
            });

            filiereRepository.deleteById(id);
            return true;
        }
        return false;
    }
}