package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "utilisateur_favoris_epreuve")
@IdClass(UtilisateurFavorisEpreuve.UtilisateurFavorisEpreuveId.class)
public class UtilisateurFavorisEpreuve {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UtilisateurFavorisEpreuveId implements Serializable {
        private Integer utilisateur; // Nom du champ dans l'entité
        private String epreuve;      // Nom du champ dans l'entité
    }

    @Id
    @Column(name = "id_utilisateur")
    private Integer utilisateur; // Mappé à l'ID de l'utilisateur

    @Id
    @Column(name = "code_epreuve")
    private String epreuve;      // Mappé au code de l'épreuve

    @Column(name = "date_ajout_favori")
    private LocalDateTime dateAjoutFavori;

    // Relation Many-to-One avec Utilisateur
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", referencedColumnName = "id_utilisateur", insertable = false, updatable = false)
    private Utilisateur utilisateurEntity; // Pour éviter la confusion avec le champ 'utilisateur' (Integer)

    // Relation Many-to-One avec Epreuve
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_epreuve", referencedColumnName = "code_epreuve", insertable = false, updatable = false)
    private Epreuve epreuveEntity; // Pour éviter la confusion avec le champ 'epreuve' (String)
}
