package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CorrectionRequestDTO {

    // Pas d'ID pour la création (auto-généré)
    // Pour la mise à jour, l'ID sera dans le @PathVariable

    private String commentaire; // Si vous souhaitez ajouter un champ commentaire pour la correction
    // (votre entité Correction actuelle n'en a pas, mais c'est courant)

    private LocalDateTime dateAjout; // Date de la correction, peut être envoyée ou générée par le service

    // IDs des entités liées pour établir les relations
    private String codeEpreuve; // Clé primaire de l'épreuve
    private Integer idProfesseur; // Clé primaire du professeur
}