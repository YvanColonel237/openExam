package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "professeur") // Mappée à la table SQL 'professeur'
public class Professeur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id_professeur est auto_increment dans la DB
    @Column(name = "id_professeur") // Mappé à id_professeur
    private Integer idProfesseur;

    // Relation OneToOne avec Utilisateur.
    // 'id_utilisateur' est la clé étrangère et unique dans la table 'professeur'.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", referencedColumnName = "id_utilisateur", unique = true, nullable = false)
    private Utilisateur utilisateur; // Le champ qui référence l'entité Utilisateur

    @Column(name = "specialite_professeur") // Mappé à 'specialite_professeur' pour plus de clarté
    private String specialiteProfesseur; // Renommé

    @Column(name = "biographie_professeur") // Mappé à 'biographie_professeur' pour plus de clarté
    private String biographieProfesseur; // Renommé

    @Column(name = "statut_professeur") // Mappé à 'statut_professeur' pour plus de clarté
    private String statutProfesseur; // Renommé

    // Relations inverses (OneToMany) pour les épreuves et corrections créées par ce professeur
    @OneToMany(mappedBy = "professeur", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Epreuve> epreuvesCrees = new HashSet<>();

    @OneToMany(mappedBy = "professeur", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Correction> correctionsCrees = new HashSet<>();

    // La relation 'corrigerEnseignants' a été supprimée
    // car les associations avec Epreuve et Correction sont désormais directes via id_professeur.
}