package com.OpenExam.openExam.modeles;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "examen")
public class Examen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_examen")
    private Integer idExamen;

    @Column(name = "date_examen")
    private LocalDate dateExamen;

    @Column(name = "libelle_examen", nullable = false)
    private String libelleExamen;

    // J'ai changé le FetchType en EAGER pour charger les données directement
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_filiere", referencedColumnName = "id_filiere", nullable = true)
    private Filiere filiere;

    // J'ai changé le FetchType en EAGER pour charger les données directement
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_niveau", referencedColumnName = "id_niveau", nullable = true)
    private Niveau niveau;

    // On conserve le @JsonIgnore pour éviter la boucle de sérialisation et pour des raisons de performance
    @JsonIgnore
    @OneToMany(mappedBy = "examen", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Epreuve> epreuves = new HashSet<>();
}