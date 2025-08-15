package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "utilisateur") // Correspond au nom de la table SQL 'utilisateur'
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Correspond à AUTO_INCREMENT dans la BDD
    @Column(name = "id_utilisateur") // Mappé à la colonne 'id_utilisateur'
    private Integer idUtilisateur;

    @Column(name = "date_creation") // Mappé à la colonne 'date_creation'
    private LocalDateTime dateCreation;

    @Column(name = "type_utilisateur") // Mappé à la colonne 'type_utilisateur'
    private String typeUtilisateur;

    @Column(name = "email_connexion", unique = true, nullable = false) // Mappé à la colonne 'email_connexion'
    private String emailConnexion;

    @Column(name = "mot_de_passe", nullable = false) // Mappé à la colonne 'mot_de_passe'
    private String motDePasse;

    // Relations inverses (OneToOne) vers les profils spécifiques
    // 'mappedBy' pointe vers le nom du champ de l'entité propriétaire (ex: dans Administrateur, le champ 'utilisateur')
    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Administrateur administrateur;

    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Professeur professeur;

    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Candidat candidat;
}