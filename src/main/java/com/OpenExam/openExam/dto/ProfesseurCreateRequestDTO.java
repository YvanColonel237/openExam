package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfesseurCreateRequestDTO {

    // Champ requis pour la création de l'utilisateur
    private String email;

    // Champs spécifiques au Professeur
    private String specialiteProfesseur;
    private String biographieProfesseur;
    private String statutProfesseur;
}