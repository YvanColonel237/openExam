// Dans com.OpenExam.openExam.dto/FiliereRequestDTO.java (comme suggéré précédemment)

package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FiliereRequestDTO {
    private String nomFiliere;
    private String codeFiliere;
    private String description;
    private String niveauEtudeSpecifique;
    private String departement;
}