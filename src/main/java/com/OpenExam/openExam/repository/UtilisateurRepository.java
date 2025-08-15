package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Utilisateur; // Importe la nouvelle entité Utilisateur
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
// Le repository est maintenant pour l'entité Utilisateur, et sa clé primaire est Integer
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {
    // La méthode est renommée pour correspondre au champ 'emailConnexion' de l'entité Utilisateur
    Optional<Utilisateur> findByEmailConnexion(String emailConnexion);

}