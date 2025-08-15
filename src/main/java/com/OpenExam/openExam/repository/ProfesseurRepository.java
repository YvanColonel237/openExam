package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Professeur; // Importe la nouvelle entité Professeur
import com.OpenExam.openExam.modeles.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// import com.OpenExam.openExam.modeles.Enseignant.EnseignantId; // Plus nécessaire

@Repository
// Le repository est maintenant pour l'entité Professeur, et sa clé primaire est Integer
public interface ProfesseurRepository extends JpaRepository<Professeur, Integer> {
    Optional<Professeur> findByUtilisateur(Utilisateur utilisateur);
    // Les méthodes findByEmailEn et findByIdCompte ont été supprimées
    // car les champs correspondants ne sont plus dans l'entité Professeur
    // et/ou la clé primaire a changé.

    // Si vous avez besoin de chercher un professeur par l'email de son utilisateur lié,
    // vous devrez soit faire une requête personnalisée avec @Query, soit une logique dans un service
    // qui utilise le UtilisateurRepository.
    // Exemple de requête personnalisée (si vous voulez la rajouter plus tard):
    // @Query("SELECT p FROM Professeur p JOIN p.utilisateur u WHERE u.emailConnexion = :email")
    // Optional<Professeur> findByUtilisateurEmailConnexion(@Param("email") String email);
}