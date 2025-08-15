package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NiveauResponseDtoBasique {
    private Integer idNiveau;
    private String nomNiveau; // Assurez-vous que ce nom correspond à votre entité Niveau
}
