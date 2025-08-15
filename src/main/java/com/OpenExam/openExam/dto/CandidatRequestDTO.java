package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidatRequestDTO {

    // Champs spécifiques au Candidat que l'on peut mettre à jour
    private LocalDate dateInscription; // Si on permet de modifier cette date
    private String statutCandidat;


}