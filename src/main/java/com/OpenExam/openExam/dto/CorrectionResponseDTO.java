package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CorrectionResponseDTO {

    private Integer idCorrection;
    private String cheminDocument; // Nom du fichier document sur le serveur
    private String cheminVideo;    // Nom du fichier vidéo sur le serveur
    private LocalDateTime dateAjout;

    // Informations des entités liées
    private String codeEpreuve;
    private String libelleEpreuve; // Pour afficher le libellé de l'épreuve associée

    private Integer idProfesseur;
    private String nomProfesseur;    // Pour afficher le nom du professeur
    private String prenomProfesseur; // Pour afficher le prénom du professeur
}