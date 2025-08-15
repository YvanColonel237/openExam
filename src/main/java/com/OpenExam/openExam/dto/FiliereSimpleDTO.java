// Dans com.OpenExam.openExam.dto/FiliereSimpleDTO.java

package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FiliereSimpleDTO {
    private Integer idFiliere;
    private String nomFiliere;
    private String codeFiliere;
    // Pas d'autres champs ni de listes pour maintenir la simplicité et éviter les cycles.
}