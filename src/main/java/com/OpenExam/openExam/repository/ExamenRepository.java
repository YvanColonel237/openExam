package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Examen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamenRepository extends JpaRepository<Examen, Integer> {
    // Aucune méthode personnalisée n'est définie ici, ce qui est correct si les requêtes
    // standard de JpaRepository sont suffisantes pour l'entité Examen.

    // Si des besoins de recherche spécifiques apparaissent (ex: par libellé, par filière/niveau liés),
    // vous pourrez les ajouter ici:
    // Optional<Examen> findByLibelleExamen(String libelle);
    // List<Examen> findByFiliereIdFiliere(Integer idFiliere);
    // List<Examen> findByNiveauIdNiveau(Integer idNiveau);
}