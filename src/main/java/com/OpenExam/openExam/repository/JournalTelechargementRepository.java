package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.JournalTelechargement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface JournalTelechargementRepository extends JpaRepository<JournalTelechargement, Integer> {


    List<JournalTelechargement> findByCandidatIdCandidat(Integer idCandidat);

    // Cette méthode reste inchangée car la relation avec Epreuve n'a pas été modifiée
    List<JournalTelechargement> findByEpreuve_CodeEpreuve(String codeEpreuve);

    // ANCIEN : List<JournalTelechargement> findByUtilisateur_IdUtilisateurAndEpreuve_CodeEpreuve(Integer idUtilisateur, String codeEpreuve);
    // NOUVEAU : Utilise 'candidat' au lieu de 'utilisateur'
    List<JournalTelechargement> findByCandidat_IdCandidatAndEpreuve_CodeEpreuve(Integer idCandidat, String codeEpreuve);

    // Cette méthode était déjà correcte et reste inchangée
    List<JournalTelechargement> findByDateTelechargementAfter(LocalDateTime date);

    List<JournalTelechargement> findByCandidat_IdCandidat(Integer idCandidat);
}