package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.UtilisateurFavorisEpreuve;
import com.OpenExam.openExam.modeles.UtilisateurFavorisEpreuve.UtilisateurFavorisEpreuveId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurFavorisEpreuveRepository extends JpaRepository<UtilisateurFavorisEpreuve, UtilisateurFavorisEpreuveId> {
    // Méthodes de recherche courantes
    List<UtilisateurFavorisEpreuve> findByUtilisateur(Integer idUtilisateur);
    List<UtilisateurFavorisEpreuve> findByEpreuve(String codeEpreuve);
    Optional<UtilisateurFavorisEpreuve> findByUtilisateurAndEpreuve(Integer idUtilisateur, String codeEpreuve);

    // Pour vérifier si un favori existe
    boolean existsByUtilisateurAndEpreuve(Integer idUtilisateur, String codeEpreuve);
}
