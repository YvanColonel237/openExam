package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EpreuveResponseDTO {

    private String codeEpreuve;
    private String libelleEpreuve;
    private Integer creditEpreuve;
    private Integer anneeEpreuve;
    private Integer dureeEpreuve;
    private String cheminFichier;
    private Integer nombreTelechargements;
    private LocalDateTime dateAjout;

    // Informations des entités liées (seulement les IDs et/ou libellés nécessaires)
    // Basées sur les clés étrangères dans la table `epreuve`
    private Integer idExamen;
    private String libelleExamen; // Assurez-vous que 'Examen' a un attribut 'libelleExamen'

    private String codeMatiere;
    private String libelleMatiere; // Assurez-vous que 'Matiere' a un attribut 'libelleMatiere'

    private Integer idFiliere;
    private String libelleFiliere; // Assurez-vous que 'Filiere' a un attribut 'libelleFiliere'

    private Integer idNiveau;
    private String nomNiveau; // Assurez-vous que 'Niveau' a un attribut 'libelleNiveau'

    private Integer idProfesseur;
    private String nomProfesseur; // Assurez-vous que 'Professeur' a un attribut 'nomProfesseur'
    private String prenomProfesseur; // Assurez-vous que 'Professeur' a un attribut 'prenomProfesseur'
}
