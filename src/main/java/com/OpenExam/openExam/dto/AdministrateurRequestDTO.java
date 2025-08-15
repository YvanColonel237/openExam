package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// Pas besoin de validation ici car elle est déjà sur l'entité,
// et le service se charge d'appeler les méthodes de persistance qui déclenchent la validation JPA.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdministrateurRequestDTO {

    // Champs spécifiques à l'Administrateur que l'on peut mettre à jour
    private String nomAdministrateur;
    private String codeEtablissement;

    // Pas de champs Utilisateur ici, car ils sont gérés ailleurs
    // ou ne sont pas destinés à être modifiés via ce DTO de requête.
}