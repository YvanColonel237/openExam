package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JournalTelechargementRequestDTO {

    // L'ID du candidat qui a effectué le téléchargement
    private Integer idCandidat;

    // Le code de l'épreuve qui a été téléchargée
    private String codeEpreuve;

    // La date et l'heure du téléchargement (peut être fournie par le client ou générée par le serveur)
    private LocalDateTime dateTelechargement;
}