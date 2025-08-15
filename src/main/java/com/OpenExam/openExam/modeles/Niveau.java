// Dans com.OpenExam.openExam.modeles/Niveau.java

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
@Table(name = "niveau")
public class Niveau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_niveau")
    private Integer idNiveau;

    @Column(name = "nom_niveau", nullable = false, unique = true)
    private String nomNiveau;

    // --- CHANGEMENT ICI : Relation OneToMany vers NiveauFiliere ---
    @OneToMany(mappedBy = "niveau", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore // Important pour éviter les boucles de sérialisation
    private Set<NiveauFiliere> niveauFilieres = new HashSet<>();

    // --- NOUVELLES MÉTHODES D'AIDE pour la bidirectionnalité avec NiveauFiliere ---
    public void addNiveauFiliere(NiveauFiliere niveauFiliere) {
        if (this.niveauFilieres == null) {
            this.niveauFilieres = new HashSet<>();
        }
        this.niveauFilieres.add(niveauFiliere);
        // La gestion de la bidirectionnalité inverse (niveauFiliere.setNiveau(this))
        // se fera généralement dans le service lors de la création de NiveauFiliere
    }

    public void removeNiveauFiliere(NiveauFiliere niveauFiliere) {
        if (this.niveauFilieres != null) {
            this.niveauFilieres.remove(niveauFiliere);
        }
        // Pas besoin de niveauFiliere.setNiveau(null) car orphanRemoval=true se chargera de la suppression
    }

    // Maintenez votre relation OneToMany avec Matiere si elle est utilisée ailleurs
    @OneToMany(mappedBy = "niveau", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Matiere> matieres = new HashSet<>();

    public void addMatiere(Matiere matiere) {
        if (this.matieres == null) {
            this.matieres = new HashSet<>();
        }
        this.matieres.add(matiere);
        if (matiere != null && !this.equals(matiere.getNiveau())) {
            matiere.setNiveau(this);
        }
    }

    public void removeMatiere(Matiere matiere) {
        if (this.matieres != null) {
            this.matieres.remove(matiere);
        }
        if (matiere != null && this.equals(matiere.getNiveau())) {
            matiere.setNiveau(null);
        }
    }
}