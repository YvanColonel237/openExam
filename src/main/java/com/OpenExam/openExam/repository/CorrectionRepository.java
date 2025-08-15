package com.OpenExam.openExam.repository;

import com.OpenExam.openExam.modeles.Correction; // Importe la nouvelle entité Correction
import com.OpenExam.openExam.modeles.Epreuve; // Assurez-vous d'importer l'entité Epreuve
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
// Le repository est maintenant pour l'entité Correction, et sa clé primaire est Integer
public interface CorrectionRepository extends JpaRepository<Correction, Integer> {

    /**
     * Recherche des corrections par le code de l'épreuve associée.
     * Le nom de la méthode doit suivre la convention : findBy[NomDeLaRelation][NomDuChampDansLaRelation].
     * Dans votre entité Correction, le champ de relation est 'epreuve' de type Epreuve.
     * Dans l'entité Epreuve, la clé primaire est 'codeEpreuve'.
     */
    List<Correction> findByEpreuveCodeEpreuve(String codeEpreuve);
}