package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NiveauResponseDto {
    private Integer idNiveau;
    private String nomNiveau; // Ou libelleNiveau si c'est votre champ dans l'entité
    private List<MatiereResponseDtoBasique> matieres;
    private List<FiliereSimpleDTO> filieres; // <-- Liste de DTOs simples de Filiere
}