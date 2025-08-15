package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Candidat;
import com.OpenExam.openExam.modeles.Utilisateur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidatRepository extends JpaRepository<Candidat, Integer> {

    Optional<Candidat> findByUtilisateur(Utilisateur utilisateur);
    Optional<Candidat> findByUtilisateurIdUtilisateur(Integer idUtilisateur);

    // Utilisez @Query pour spécifier explicitement la requête
    @EntityGraph(attributePaths = "epreuvesFavorites")
    @Query("SELECT c FROM Candidat c WHERE c.idCandidat = :idCandidat")
    Optional<Candidat> findByIdWithFavorites(@Param("idCandidat") Integer idCandidat);

}