package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Table(name = "epreuve") // Mappée à la table SQL 'epreuve'
public class Epreuve {

    @Id
    @Column(name = "code_epreuve", nullable = false, unique = true)
    private String codeEpreuve;

    @Column(name = "libelle_epreuve", nullable = false)
    private String libelleEpreuve;

    @Column(name = "credit_epreuve")
    private Integer creditEpreuve;

    @Column(name = "annee_epreuve")
    private Integer anneeEpreuve;

    @Column(name = "duree_epreuve")
    private Integer dureeEpreuve;

    @Column(name = "chemin_fichier")
    private String cheminFichier;

    @Column(name = "nombre_telechargements")
    private Integer nombreTelechargements = 0; // Initialisation par défaut

    @Column(name = "date_ajout")
    private LocalDateTime dateAjout; // Type LocalDateTime pour inclure l'heure

    // --- Relations Many-to-One (clés étrangères dans la table epreuve) ---

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_examen", referencedColumnName = "id_examen", nullable = true)
    private Examen examen; // Mappée à l'entité Examen via id_examen

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_matiere", referencedColumnName = "code_matiere", nullable = true)
    private Matiere matiere; // Mappée à l'entité Matiere via code_matiere

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_filiere", referencedColumnName = "id_filiere", nullable = true)
    private Filiere filiere; // Mappée à l'entité Filiere via id_filiere

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_niveau", referencedColumnName = "id_niveau", nullable = true)
    private Niveau niveau; // Mappée à l'entité Niveau via id_niveau

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_professeur", referencedColumnName = "id_professeur", nullable = true)
    private Professeur professeur; // Mappée à l'entité Professeur via id_professeur

    // --- Relations One-to-Many inverses (si elles existent dans les entités liées) ---
    // Ces relations ne sont pas directement définies par les colonnes de 'epreuve',
    // mais elles sont importantes pour Jackson si elles sont bidirectionnelles.
    // L'ajout de DTOs est la meilleure solution pour gérer ça.

    @OneToMany(mappedBy = "epreuve", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Correction> corrections = new HashSet<>();

    @OneToMany(mappedBy = "epreuve", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JournalTelechargement> journalTelechargements = new HashSet<>();

    // --- Relation Many-to-Many inverse (gérée par Candidat) ---

    @ManyToMany(mappedBy = "epreuvesFavorites")
    private Set<Candidat> favoritedByCandidats = new HashSet<>();
}