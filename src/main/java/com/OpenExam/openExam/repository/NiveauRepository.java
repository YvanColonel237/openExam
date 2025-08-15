package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Niveau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NiveauRepository extends JpaRepository<Niveau, Integer> {
    Optional<Niveau> findByNomNiveau(String nomNiveau);
    // Aucune méthode personnalisée n'est définie ici, ce qui est correct si les requêtes
    // standard de JpaRepository sont suffisantes pour l'entité Niveau.

    // Si des besoins de recherche spécifiques apparaissent (ex: par nom),
    // vous pourrez les ajouter ici:
    // Optional<Niveau> findByNomNiveau(String nomNiveau);
}