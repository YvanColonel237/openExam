package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "niveau_filiere") // Nom de la table SQL
@IdClass(NiveauFiliere.NiveauFiliereId.class) // Utilisé pour les clés primaires composites
public class NiveauFiliere {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NiveauFiliereId implements Serializable {
        // Les noms des champs ici doivent correspondre aux noms des champs @Id de l'entité parente
        @Column(name = "id_niveau") // Ajout de @Column pour clarifier le mappage dans la classe Id
        private Integer idNiveau; // Renommé pour correspondre à id_niveau
        @Column(name = "id_filiere") // Ajout de @Column pour clarifier le mappage dans la classe Id
        private Integer idFiliere; // Renommé pour correspondre à id_filiere
    }

    @Id
    @Column(name = "id_niveau") // Mappé à id_niveau
    private Integer idNiveau; // Renommé pour correspondre au champ 'idNiveau' dans NiveauFiliereId

    @Id
    @Column(name = "id_filiere") // Mappé à id_filiere
    private Integer idFiliere; // Renommé pour correspondre au champ 'idFiliere' dans NiveauFiliereId

    // Relation ManyToOne vers Niveau
    // 'id_niveau' est la clé étrangère dans la table de jointure.
    // insertable=false, updatable=false car ces colonnes font partie de la clé primaire composite
    // et sont gérées par la relation ManyToMany de Filiere et Niveau.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_niveau", referencedColumnName = "id_niveau", insertable = false, updatable = false)
    private Niveau niveau; // Renommé pour plus de simplicité, car le contexte est clair

    // Relation ManyToOne vers Filiere
    // 'id_filiere' est la clé étrangère dans la table de jointure.
    // insertable=false, updatable=false pour la même raison que ci-dessus.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_filiere", referencedColumnName = "id_filiere", insertable = false, updatable = false)
    private Filiere filiere; // Renommé pour plus de simplicité, car le contexte est clair
}