// Dans com.OpenExam.openExam.modeles/Filiere.java

package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.HashSet;
import java.util.Set; // Ou List

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "filiere")
public class Filiere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_filiere")
    private Integer idFiliere;

    @Column(name = "nom_filiere", nullable = false, unique = true)
    private String nomFiliere;

    @Column(name = "code_filiere", nullable = false, unique = true)
    private String codeFiliere;

    @Column(name = "description")
    private String description;

    @Column(name = "niveau_etude_specifique")
    private String niveauEtudeSpecifique;

    @Column(name = "departement")
    private String departement;

    // --- CHANGEMENT ICI : Relation OneToMany vers NiveauFiliere ---
    @OneToMany(mappedBy = "filiere", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore // Important pour éviter les boucles de sérialisation
    private Set<NiveauFiliere> niveauFilieres = new HashSet<>();

    // --- NOUVELLES MÉTHODES D'AIDE pour la bidirectionnalité avec NiveauFiliere ---
    public void addNiveauFiliere(NiveauFiliere niveauFiliere) {
        if (this.niveauFilieres == null) {
            this.niveauFilieres = new HashSet<>();
        }
        this.niveauFilieres.add(niveauFiliere);
        // La gestion de la bidirectionnalité inverse (niveauFiliere.setFiliere(this))
        // se fera généralement dans le service lors de la création de NiveauFiliere
    }

    public void removeNiveauFiliere(NiveauFiliere niveauFiliere) {
        if (this.niveauFilieres != null) {
            this.niveauFilieres.remove(niveauFiliere);
        }
        // Pas besoin de niveauFiliere.setFiliere(null) car orphanRemoval=true se chargera de la suppression
    }
}