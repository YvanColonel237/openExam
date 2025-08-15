package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.NiveauFiliere; // Importez l'entité NiveauFiliere
import com.OpenExam.openExam.modeles.NiveauFiliere.NiveauFiliereId; // Importez la classe de clé primaire composite
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NiveauFiliereRepository extends JpaRepository<NiveauFiliere, NiveauFiliereId> {
    // Aucune méthode spécifique n'est nécessaire ici pour l'instant,
    // JpaRepository fournit déjà les opérations CRUD de base.
}