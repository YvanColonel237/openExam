package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;  // Ajouté pour une meilleure pratique
import lombok.AllArgsConstructor; // Ajouté pour une meilleure pratique

@Data
@NoArgsConstructor  // Ajouté
@AllArgsConstructor // Ajouté
public class MatiereResponseDtoBasique { // Classe renommée

    private String codeMatiere;
    private String libelleMatiere;
}