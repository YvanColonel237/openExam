package com.OpenExam.openExam.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime; // Pour la date de création de l'utilisateur

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdministrateurResponseDTO {

    private Integer idAdmin;

    // Informations spécifiques à l'Administrateur
    private String nomAdministrateur;
    private String codeEtablissement;

    // Informations de l'Utilisateur associé
    private Integer idUtilisateur;
    private String emailConnexion; // L'email qui sert à la connexion
    private String typeUtilisateur; // Le rôle/type de l'utilisateur (ex: "ADMINISTRATEUR")
    private LocalDateTime dateCreation; // Date de création du compte utilisateur
}