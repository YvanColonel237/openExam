package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfesseurRequestDTO {

    // Champs spécifiques au Professeur que l'on peut mettre à jour
    private String specialiteProfesseur;
    private String biographieProfesseur;
    private String statutProfesseur;

    // Pas de champs Utilisateur ici, car ils sont gérés ailleurs
    // ou ne sont pas destinés à être modifiés via ce contrôleur.
}