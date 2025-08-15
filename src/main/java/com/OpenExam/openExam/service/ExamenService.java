package com.OpenExam.openExam.service;

import com.OpenExam.openExam.modeles.Examen; // Assurez-vous d'importer la bonne entité Examen
import com.OpenExam.openExam.repository.ExamenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ExamenService {

    private final ExamenRepository examenRepository;

    public ExamenService(ExamenRepository examenRepository) {
        this.examenRepository = examenRepository;
    }

    /**
     * Récupère tous les examens disponibles.
     * @return Une liste de tous les examens.
     */
    public List<Examen> getAllExamens() {
        return examenRepository.findAll();
    }

    /**
     * Récupère un examen par son identifiant.
     * @param id L'identifiant de l'examen.
     * @return Un Optional contenant l'examen si trouvé, vide sinon.
     */
    public Optional<Examen> getExamenById(Integer id) {
        return examenRepository.findById(id);
    }

    /**
     * Crée un nouvel examen.
     * @param examen L'objet Examen à sauvegarder.
     * @return L'examen sauvegardé.
     */
    @Transactional
    public Examen createExamen(Examen examen) {
        // Ajouter ici des validations métiers si nécessaire avant de sauvegarder
        // Par exemple, vérifier si un examen avec le même libellé existe déjà pour la même date ou type.
        // if (examenRepository.findByLibellExamenAndDateExamen(examen.getLibelleExamen(), examen.getDateExamen()).isPresent()) {
        //     throw new RuntimeException("Un examen avec ce libellé et cette date existe déjà.");
        // }
        return examenRepository.save(examen);
    }

    /**
     * Met à jour un examen existant.
     * @param id L'identifiant de l'examen à mettre à jour.
     * @param updatedExamen L'objet Examen avec les informations mises à jour.
     * @return L'examen mis à jour, ou Optional.empty() si l'examen n'existe pas.
     */
    @Transactional
    public Optional<Examen> updateExamen(Integer id, Examen updatedExamen) {
        return examenRepository.findById(id).map(examen -> {
            // Mettre à jour les champs nécessaires
            // L'ID ne doit pas être mis à jour manuellement car c'est une clé primaire auto-générée
            // examen.setIdExamen(updatedExamen.getIdExamen()); // Supprimé cette ligne

            examen.setLibelleExamen(updatedExamen.getLibelleExamen()); // Assurez-vous que le nom du champ est correct
            examen.setDateExamen(updatedExamen.getDateExamen());     // Assurez-vous que le nom du champ est correct


            // Les champs FiliereEx et NiveauEx ne sont pas dans le DDL de l'entité Examen
            // Si ces champs existaient, ils seraient généralement des relations (@ManyToOne, @OneToOne)
            // avec d'autres entités (Filiere, Niveau) et non des String directes.
            // Si ils sont destinés à être des String, assurez-vous qu'ils existent dans votre entité Examen.
            // Pour l'instant, je les commente si l'entité Examen ne les contient pas directement.
            // examen.setFiliereEx(updatedExamen.getFiliereEx());
            // examen.setNiveauEx(updatedExamen.getNiveauEx());

            return examenRepository.save(examen);
        });
    }

    /**
     * Supprime un examen par son identifiant.
     * @param id L'identifiant de l'examen à supprimer.
     * @return true si l'examen a été supprimé, false sinon.
     */
    @Transactional
    public boolean deleteExamen(Integer id) {
        if (examenRepository.existsById(id)) {
            examenRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public long countAll() {
        return examenRepository.count();
    }
}