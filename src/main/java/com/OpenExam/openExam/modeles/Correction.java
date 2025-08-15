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
@Table(name = "correction")
public class Correction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_correction")
    private Integer idCorrection;

    @Column(name = "chemin_document")
    private String cheminDocument;

    @Column(name = "chemin_video")
    private String cheminVideo;

    @Column(name = "date_ajout")
    private LocalDateTime dateAjout;

    @Column(name = "commentaire")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_epreuve", referencedColumnName = "code_epreuve", nullable = false)
    private Epreuve epreuve;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_professeur", referencedColumnName = "id_professeur", nullable = true)
    private Professeur professeur;

}