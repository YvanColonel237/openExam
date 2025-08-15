package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Administrateur;
import com.OpenExam.openExam.modeles.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface AdministrateurRepository extends JpaRepository<Administrateur, Integer> {

    Optional<Administrateur> findByUtilisateur(Utilisateur utilisateur);
    // Si vous avez besoin de chercher un administrateur par l'email de son utilisateur lié,
    // vous devrez soit faire une requête personnalisée avec @Query, soit une logique dans un service
    // qui utilise le UtilisateurRepository.
    // Exemple de requête personnalisée (si vous voulez la rajouter plus tard):
    // @Query("SELECT a FROM Administrateur a JOIN a.utilisateur u WHERE u.emailConnexion = :email")
    // Optional<Administrateur> findByUtilisateurEmailConnexion(@Param("email") String email);
}