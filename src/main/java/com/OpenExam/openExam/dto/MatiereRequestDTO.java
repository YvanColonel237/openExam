// Dans com.OpenExam.openExam.dto/MatiereRequestDTO.java

package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatiereRequestDTO {
    private String codeMatiere;
    private String libelleMatiere;
    // L'ID du niveau sera passé séparément, pas dans ce DTO.
    // Ou vous pourriez l'inclure ici si vous le souhaitez, ex: private Integer niveauId;
}