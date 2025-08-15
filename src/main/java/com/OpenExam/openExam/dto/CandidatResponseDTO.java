package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime; // Pour la date de création de l'utilisateur

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidatResponseDTO {

    private Integer idCandidat;

    // Informations spécifiques au Candidat
    private LocalDate dateInscription;
    private String statutCandidat;

    // Informations de l'Utilisateur associé (pour donner une vue complète du profil)
    private Integer idUtilisateur; // L'ID de l'utilisateur associé
    private String emailConnexion; // L'email qui sert à la connexion
    private String typeUtilisateur; // Le rôle/type de l'utilisateur (ex: "CANDIDAT")
    private LocalDateTime dateCreation; // Date de création du compte utilisateur (du champ dateCreation dans Utilisateur)
}