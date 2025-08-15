package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatiereResponseDTO {
    private String codeMatiere; // <-- CHANGEMENT ICI : L'ID est maintenant codeMatiere
    private String libelleMatiere;
    private NiveauSimpleDTO niveau;
}