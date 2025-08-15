package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "matiere") // Mappée à la table SQL 'matiere'
public class Matiere {

    @Id
    @Column(name = "code_matiere", nullable = false, unique = true) // Mappé à code_matiere, avec contraintes SQL
    private String codeMatiere;

    @Column(name = "libelle_matiere", nullable = false, unique = true) // Mappé à libelle_matiere, avec contraintes SQL
    private String libelleMatiere;

    // Relation Many-to-One avec Niveau
    // 'id_niveau' est la clé étrangère dans la table 'matiere'
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_niveau", referencedColumnName = "id_niveau", nullable = true) // Clé étrangère vers Niveau, nullable=true si ON DELETE SET NULL
    private Niveau niveau; // Mappé à l'entité Niveau

    // Pas de relation OneToMany vers Epreuve ici, car la matière est le côté 'Many' dans le ManyToOne de l'entité Epreuve.
}