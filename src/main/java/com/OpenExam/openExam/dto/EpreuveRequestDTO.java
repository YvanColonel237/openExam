package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EpreuveRequestDTO {

    private String codeEpreuve; // Clé primaire fournie par le client
    private String libelleEpreuve;
    private Integer creditEpreuve;
    private Integer anneeEpreuve;
    private Integer dureeEpreuve;
    private String cheminFichier;
    // nombreTelechargements et dateAjout ne sont généralement pas envoyés par le client

    // IDs des entités liées pour établir les relations
    private Integer idExamen;
    private String codeMatiere;
    private Integer idFiliere;
    private Integer idNiveau;
    private Integer idProfesseur;
}