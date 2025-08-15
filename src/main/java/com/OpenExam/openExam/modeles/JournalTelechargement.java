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
@Table(name = "journal_telechargement") // Mappée à la table SQL 'journal_telechargement'
public class JournalTelechargement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // id_journal est auto_increment dans la DB
    @Column(name = "id_journal") // Mappé à id_journal
    private Integer idJournal;

    // CHANGEMENT ICI : Relation Many-to-One avec Candidat (qui a effectué le téléchargement)
    // Le champ doit référencer directement Candidat, car la collection est dans Candidat.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_candidat", referencedColumnName = "id_candidat", nullable = false)
    private Candidat candidat; // Renommé de 'utilisateur' à 'candidat' et type Candidat

    // Relation Many-to-One avec Epreuve (qui a été téléchargée)
    // 'code_epreuve' est la clé étrangère dans la table 'journal_telechargement'
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_epreuve", referencedColumnName = "code_epreuve", nullable = false)
    private Epreuve epreuve;

    @Column(name = "date_telechargement") // Mappé à date_telechargement
    private LocalDateTime dateTelechargement;
}