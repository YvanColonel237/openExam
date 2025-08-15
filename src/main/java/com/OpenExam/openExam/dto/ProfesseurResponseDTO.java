package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime; // Pour la date de création de l'utilisateur

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfesseurResponseDTO {

    private Integer idProfesseur;

    // Informations spécifiques au Professeur
    private String specialiteProfesseur;
    private String biographieProfesseur;
    private String statutProfesseur;

    // Informations de l'Utilisateur associé
    private Integer idUtilisateur;
    private String emailConnexion; // L'email qui sert à la connexion
    private String typeUtilisateur; // Le rôle/type de l'utilisateur (ex: "PROFESSEUR")

}