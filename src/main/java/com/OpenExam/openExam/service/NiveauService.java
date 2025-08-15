// Dans com.OpenExam.openExam.service/NiveauService.java

package com.OpenExam.openExam.service;

import com.OpenExam.openExam.modeles.Niveau;
import com.OpenExam.openExam.modeles.Filiere;
import com.OpenExam.openExam.modeles.Matiere;
import com.OpenExam.openExam.modeles.NiveauFiliere; // <-- NOUVEAU : Import de l'entité de jointure
import com.OpenExam.openExam.repository.NiveauRepository;
import com.OpenExam.openExam.repository.FiliereRepository;
import com.OpenExam.openExam.repository.NiveauFiliereRepository; // <-- NOUVEAU : Repository pour NiveauFiliere

import com.OpenExam.openExam.dto.NiveauRequestDTO;
import com.OpenExam.openExam.dto.NiveauResponseDto;
import com.OpenExam.openExam.dto.NiveauSimpleDTO;
import com.OpenExam.openExam.dto.FiliereSimpleDTO;
import com.OpenExam.openExam.dto.MatiereResponseDtoBasique;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.hibernate.Hibernate;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NiveauService {

    private final NiveauRepository niveauRepository;
    private final FiliereRepository filiereRepository;
    private final NiveauFiliereRepository niveauFiliereRepository; // <-- NOUVEAU : Injection du repository

    public NiveauService(NiveauRepository niveauRepository, FiliereRepository filiereRepository, NiveauFiliereRepository niveauFiliereRepository) {
        this.niveauRepository = niveauRepository;
        this.filiereRepository = filiereRepository;
        this.niveauFiliereRepository = niveauFiliereRepository;
    }

    // --- Méthodes de conversion DTO-Entité pour les DTOs "simples" ---

    /**
     * Convertit une entité Filiere en son DTO simple (FiliereSimpleDTO).
     * Utilisé pour imbriquer des informations de Filiere dans NiveauResponseDto.
     */
    private FiliereSimpleDTO convertFiliereToSimpleDto(Filiere filiere) {
        if (filiere == null) {
            return null;
        }
        FiliereSimpleDTO dto = new FiliereSimpleDTO();
        dto.setIdFiliere(filiere.getIdFiliere());
        dto.setNomFiliere(filiere.getNomFiliere());
        dto.setCodeFiliere(filiere.getCodeFiliere());
        return dto;
    }

    /**
     * Convertit une entité Matiere en son DTO basique (MatiereResponseDtoBasique).
     * Utilisé pour imbriquer des informations de Matiere dans NiveauResponseDto.
     */
    private MatiereResponseDtoBasique convertMatiereToBasiqueDto(Matiere matiere) {
        if (matiere == null) {
            return null;
        }
        MatiereResponseDtoBasique dto = new MatiereResponseDtoBasique();
        dto.setCodeMatiere(matiere.getCodeMatiere());
        dto.setLibelleMatiere(matiere.getLibelleMatiere());
        return dto;
    }

    /**
     * Convertit une entité Niveau en son DTO complet (NiveauResponseDto).
     * Cette méthode gère le mappage des relations Many-to-Many (Filieres via NiveauFiliere)
     * et One-to-Many (Matieres) en utilisant leurs DTOs simples/basiques.
     */
    private NiveauResponseDto convertToDto(Niveau niveau) {
        NiveauResponseDto dto = new NiveauResponseDto();
        dto.setIdNiveau(niveau.getIdNiveau());
        dto.setNomNiveau(niveau.getNomNiveau());

        // Mappage des Matières associées (collection OneToMany)
        if (niveau.getMatieres() != null && Hibernate.isInitialized(niveau.getMatieres())) {
            List<MatiereResponseDtoBasique> matiereDtos = niveau.getMatieres().stream()
                    .map(this::convertMatiereToBasiqueDto)
                    .collect(Collectors.toList());
            dto.setMatieres(matiereDtos);
        } else if (niveau.getMatieres() == null) {
            dto.setMatieres(List.of());
        }

        // <-- CHANGEMENT ICI : Mappage des Filières associées (via NiveauFiliere)
        if (niveau.getNiveauFilieres() != null && Hibernate.isInitialized(niveau.getNiveauFilieres())) {
            List<FiliereSimpleDTO> filiereDtos = niveau.getNiveauFilieres().stream()
                    .map(NiveauFiliere::getFiliere) // Obtient l'entité Filiere depuis NiveauFiliere
                    .map(this::convertFiliereToSimpleDto) // Convertit Filiere en FiliereSimpleDTO
                    .collect(Collectors.toList());
            dto.setFilieres(filiereDtos);
        } else if (niveau.getNiveauFilieres() == null) {
            dto.setFilieres(List.of());
        }

        return dto;
    }

    /**
     * Convertit un NiveauRequestDTO en une entité Niveau.
     */
    private Niveau convertToEntity(NiveauRequestDTO dto) {
        Niveau niveau = new Niveau();
        niveau.setNomNiveau(dto.getNomNiveau());
        return niveau;
    }

    // --- Méthodes de Service CRUD pour l'entité Niveau ---

    @Transactional(readOnly = true)
    public List<NiveauResponseDto> getAllNiveaux() {
        return niveauRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<NiveauResponseDto> getNiveauById(Integer id) {
        return niveauRepository.findById(id)
                .map(niveau -> {
                    // Initialise explicitement les collections lazy
                    Hibernate.initialize(niveau.getMatieres());
                    Hibernate.initialize(niveau.getNiveauFilieres()); // <-- CHANGEMENT ICI : Initialise niveauFilieres
                    return convertToDto(niveau);
                });
    }

    @Transactional
    public NiveauResponseDto createNiveau(NiveauRequestDTO niveauRequestDTO, Set<Integer> filiereIds) {
        if (niveauRepository.findByNomNiveau(niveauRequestDTO.getNomNiveau()).isPresent()) {
            throw new RuntimeException("Un niveau avec le nom '" + niveauRequestDTO.getNomNiveau() + "' existe déjà.");
        }

        Niveau niveau = convertToEntity(niveauRequestDTO);
        Niveau savedNiveau = niveauRepository.save(niveau); // Sauvegarde d'abord le niveau pour obtenir son ID

        // Gérer les associations avec les Filières via NiveauFiliere
        if (filiereIds != null && !filiereIds.isEmpty()) {
            filiereIds.forEach(filiereId -> {
                Filiere filiere = filiereRepository.findById(filiereId)
                        .orElseThrow(() -> new IllegalArgumentException("Filière avec l'ID " + filiereId + " introuvable."));

                // Créer une nouvelle instance de NiveauFiliere
                NiveauFiliere niveauFiliere = new NiveauFiliere();
                niveauFiliere.setIdNiveau(savedNiveau.getIdNiveau()); // Définir l'ID du Niveau
                niveauFiliere.setIdFiliere(filiere.getIdFiliere()); // Définir l'ID de la Filiere
                niveauFiliere.setNiveau(savedNiveau); // Lier l'objet Niveau
                niveauFiliere.setFiliere(filiere); // Lier l'objet Filiere

                // Ajouter l'association bidirectionnelle
                savedNiveau.addNiveauFiliere(niveauFiliere);
                filiere.addNiveauFiliere(niveauFiliere); // Ajouter à la collection dans Filiere aussi

                niveauFiliereRepository.save(niveauFiliere); // Sauvegarder l'entité de jointure
            });
        }
        // Initialise les collections avant de les mapper dans le DTO
        Hibernate.initialize(savedNiveau.getMatieres());
        Hibernate.initialize(savedNiveau.getNiveauFilieres()); // <-- CHANGEMENT ICI
        return convertToDto(savedNiveau);
    }

    @Transactional
    public Optional<NiveauResponseDto> updateNiveau(Integer id, NiveauRequestDTO niveauRequestDTO, Set<Integer> filiereIds) {
        return niveauRepository.findById(id).map(existingNiveau -> {
            // Mise à jour du nom du Niveau
            if (!existingNiveau.getNomNiveau().equals(niveauRequestDTO.getNomNiveau())) {
                if (niveauRepository.findByNomNiveau(niveauRequestDTO.getNomNiveau()).isPresent() &&
                        !niveauRequestDTO.getNomNiveau().equals(existingNiveau.getNomNiveau())) { // Assurez-vous que ce n'est pas le même niveau
                    throw new RuntimeException("Un autre niveau avec le nom '" + niveauRequestDTO.getNomNiveau() + "' existe déjà.");
                }
                existingNiveau.setNomNiveau(niveauRequestDTO.getNomNiveau());
            }

            // <-- CHANGEMENT ICI : Gestion de la mise à jour des associations de Filières via NiveauFiliere
            if (filiereIds != null) {
                // Obtenir les associations actuelles pour ce niveau
                Set<NiveauFiliere> currentNiveauFilieres = new HashSet<>(existingNiveau.getNiveauFilieres());
                Set<Integer> currentFiliereIds = currentNiveauFilieres.stream()
                        .map(nf -> nf.getFiliere().getIdFiliere())
                        .collect(Collectors.toSet());

                // 1. Supprimer les associations qui ne sont plus dans filiereIds
                currentNiveauFilieres.forEach(nf -> {
                    if (!filiereIds.contains(nf.getFiliere().getIdFiliere())) {
                        existingNiveau.removeNiveauFiliere(nf); // Gérer la bidirectionnalité dans Niveau
                        nf.getFiliere().removeNiveauFiliere(nf); // Gérer la bidirectionnalité dans Filiere
                        niveauFiliereRepository.delete(nf); // Supprimer l'entité de jointure
                    }
                });
                // S'assure que la collection est vidée des éléments supprimés (important pour orphanRemoval)
                existingNiveau.getNiveauFilieres().retainAll(currentNiveauFilieres.stream()
                        .filter(nf -> filiereIds.contains(nf.getFiliere().getIdFiliere()))
                        .collect(Collectors.toSet()));


                // 2. Ajouter les nouvelles associations (celles qui ne sont pas déjà présentes)
                filiereIds.forEach(newFiliereId -> {
                    if (!currentFiliereIds.contains(newFiliereId)) {
                        Filiere filiere = filiereRepository.findById(newFiliereId)
                                .orElseThrow(() -> new IllegalArgumentException("Filière avec l'ID " + newFiliereId + " introuvable lors de la mise à jour."));

                        NiveauFiliere niveauFiliere = new NiveauFiliere();
                        niveauFiliere.setIdNiveau(existingNiveau.getIdNiveau());
                        niveauFiliere.setIdFiliere(filiere.getIdFiliere());
                        niveauFiliere.setNiveau(existingNiveau);
                        niveauFiliere.setFiliere(filiere);

                        existingNiveau.addNiveauFiliere(niveauFiliere);
                        filiere.addNiveauFiliere(niveauFiliere);
                        niveauFiliereRepository.save(niveauFiliere);
                    }
                });
            }


            Niveau savedNiveau = niveauRepository.save(existingNiveau);
            // Initialise les collections avant de les mapper dans le DTO
            Hibernate.initialize(savedNiveau.getMatieres());
            Hibernate.initialize(savedNiveau.getNiveauFilieres()); // <-- CHANGEMENT ICI
            return convertToDto(savedNiveau);
        });
    }

    @Transactional
    public boolean deleteNiveau(Integer id) {
        Optional<Niveau> niveauOptional = niveauRepository.findById(id);
        if (niveauOptional.isPresent()) {
            Niveau niveauToDelete = niveauOptional.get();

            // <-- CHANGEMENT ICI : Gérer la désassociation des Filières via NiveauFiliere
            // Puisque CascadeType.ALL et orphanRemoval=true sont configurés sur @OneToMany(mappedBy="niveau")
            // dans l'entité Niveau vers NiveauFiliere, la suppression du Niveau entraînera la suppression
            // de toutes les entités NiveauFiliere associées.
            // Il est cependant important de gérer la bidirectionnalité du côté Filiere *avant* la suppression.
            Set<NiveauFiliere> niveauFilieresToClear = new HashSet<>(niveauToDelete.getNiveauFilieres());
            for (NiveauFiliere nf : niveauFilieresToClear) {
                if (nf.getFiliere() != null) {
                    nf.getFiliere().removeNiveauFiliere(nf); // Désassocie du côté Filiere
                }
            }
            // La collection sera vidée automatiquement par orphanRemoval, mais la boucle aide à la bidirectionnalité.


            // Gérer la relation One-to-Many avec Matiere
            // Si 'orphanRemoval = true' est configuré sur la relation dans l'entité Niveau (pour Matiere),
            // les Matières associées seront automatiquement supprimées (ou dissociées si setNiveau(null) est appelé).
            // Si des matières doivent exister sans niveau, assurez-vous qu'elles ne sont pas supprimées en cascade.
            // Sinon, l'actuel 'orphanRemoval=true' dans Matiere signifie que supprimer le Niveau supprimera les Matières liées.

            niveauRepository.delete(niveauToDelete);
            return true;
        }
        return false;
    }
}