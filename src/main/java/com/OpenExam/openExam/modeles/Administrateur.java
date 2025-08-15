package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "administrateur") // Mapped to the SQL table 'administrateur'
public class Administrateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id_admin is auto_increment in the DB
    @Column(name = "id_admin") // Mapped to id_admin
    private Integer idAdmin;

    // Critical Correction: This should be 'Utilisateur', not 'Candidat'
    // One-to-One relationship with Utilisateur (formerly Compte)
    // id_utilisateur is a unique and non-null foreign key in the administrateur table
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", referencedColumnName = "id_utilisateur", unique = true, nullable = false)
    private Utilisateur utilisateur; // Corrected: This links to the base Utilisateur entity
    @NotNull(message = "Non admin requit")
    @Column(name = "nom_administrateur") // Mapped to nom_administrateur
    private String nomAdministrateur;

    @Column(name = "code_etablissement") // Mapped to code_etablissement
    private String codeEtablissement;

}