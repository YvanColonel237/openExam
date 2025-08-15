// Dans com.OpenExam.openExam.dto/NiveauRequestDTO.java

package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
// import jakarta.validation.constraints.NotBlank; // Optionnel : pour la validation
// import jakarta.validation.constraints.Size;    // Optionnel : pour la validation

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NiveauRequestDTO {

    // Ce DTO contient les champs que le client enverra pour créer ou modifier un Niveau
    // L'ID n'est pas inclus car il est généralement généré côté serveur pour la création
    // et passé dans le chemin de l'URL pour la mise à jour.

    // @NotBlank(message = "Le nom du niveau ne peut pas être vide") // Exemple de validation
    // @Size(min = 2, max = 100, message = "Le nom du niveau doit contenir entre 2 et 100 caractères") // Exemple
    private String nomNiveau;
}