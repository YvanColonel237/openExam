package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Epreuve;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EpreuveRepository extends JpaRepository<Epreuve, String> {

    @Query("SELECT e FROM Epreuve e " +
            "LEFT JOIN FETCH e.filiere f " +
            "LEFT JOIN FETCH e.niveau n " +
            "LEFT JOIN FETCH e.examen ex " +
            "LEFT JOIN FETCH e.matiere m " +
            "WHERE (:annee IS NULL OR e.anneeEpreuve = :annee) " +
            "AND (:idExamen IS NULL OR ex.idExamen = :idExamen) " +
            "AND (:codeMatiere IS NULL OR m.codeMatiere = :codeMatiere) " +
            "AND (:idFiliere IS NULL OR f.idFiliere = :idFiliere) " +
            "AND (:idNiveau IS NULL OR n.idNiveau = :idNiveau) " +
            "AND (:searchTerm IS NULL OR lower(e.codeEpreuve) LIKE lower(concat('%', :searchTerm, '%')) " +
            "OR lower(e.libelleEpreuve) LIKE lower(concat('%', :searchTerm, '%')) " +
            "OR lower(ex.libelleExamen) LIKE lower(concat('%', :searchTerm, '%')) " +
            "OR lower(m.libelleMatiere) LIKE lower(concat('%', :searchTerm, '%')) " +
            "OR lower(f.nomFiliere) LIKE lower(concat('%', :searchTerm, '%')) " +
            "OR lower(n.nomNiveau) LIKE lower(concat('%', :searchTerm, '%')))")
    List<Epreuve> findEpreuvesByFilters(
            @Param("annee") Integer annee,
            @Param("idExamen") Integer idExamen,
            @Param("codeMatiere") String codeMatiere,
            @Param("idFiliere") Integer idFiliere,
            @Param("idNiveau") Integer idNiveau,
            @Param("searchTerm") String searchTerm);

    Optional<Epreuve> findByCodeEpreuve(String codeEpreuve);
}