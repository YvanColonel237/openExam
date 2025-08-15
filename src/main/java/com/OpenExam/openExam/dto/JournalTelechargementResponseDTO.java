package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JournalTelechargementResponseDTO {

    private Integer idJournal; // L'ID du journal de téléchargement

    private LocalDateTime dateTelechargement;

    // Informations sur le Candidat
    private Integer idCandidat;
    private String emailCandidat;
    // Informations sur l'Epreuve
    private String codeEpreuve;
    private String libelleEpreuve;

}