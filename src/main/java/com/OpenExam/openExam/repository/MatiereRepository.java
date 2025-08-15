// Dans com.OpenExam.openExam.repository/MatiereRepository.java

package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Matiere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatiereRepository extends JpaRepository<Matiere, String> { // <-- CHANGEMENT ICI : String au lieu de Integer
    Optional<Matiere> findByCodeMatiere(String codeMatiere); // Peut toujours être utile pour des recherches spécifiques si @Id n'est pas utilisé directement
    Optional<Matiere> findByLibelleMatiere(String libelleMatiere);
}