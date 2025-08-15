package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import com.OpenExam.openExam.dto.NiveauSimpleDTO; // <-- Assurez-vous d'importer celui-ci

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FiliereResponseDTO {
    private Integer idFiliere;
    private String nomFiliere;
    private String codeFiliere;
    private String description;
    private String niveauEtudeSpecifique;
    private String departement;
    private List<NiveauSimpleDTO> niveaux; // <-- Liste de DTOs simples de Niveau
}