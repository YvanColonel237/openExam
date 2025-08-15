package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NiveauSimpleDTO { // Le DTO simple pour imbrication (sans collections)
    private Integer idNiveau;
    private String nomNiveau; // Ou libelleNiveau
}