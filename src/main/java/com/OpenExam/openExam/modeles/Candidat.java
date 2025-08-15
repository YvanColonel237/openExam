package com.OpenExam.openExam.modeles;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "candidat")
public class Candidat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_candidat")
    private Integer idCandidat;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", referencedColumnName = "id_utilisateur", unique = true, nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    @Column(name = "statut_candidat")
    private String statutCandidat;

    // CHANGEMENT ICI : 'mappedBy' pointe maintenant vers le champ 'candidat' dans JournalTelechargement
    @OneToMany(mappedBy = "candidat", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JournalTelechargement> journalTelechargements = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "utilisateur_favoris_epreuve",
            joinColumns = @JoinColumn(name = "id_utilisateur", referencedColumnName = "id_utilisateur"),
            inverseJoinColumns = @JoinColumn(name = "code_epreuve", referencedColumnName = "code_epreuve")
    )
    private Set<Epreuve> epreuvesFavorites = new HashSet<>();
}