package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.RegisterRequest;
import com.OpenExam.openExam.modeles.*;
import com.OpenExam.openExam.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final AdministrateurRepository administrateurRepository;
    private final ProfesseurRepository professeurRepository;
    private final CandidatRepository candidatRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       AdministrateurRepository administrateurRepository,
                       ProfesseurRepository professeurRepository,
                       CandidatRepository candidatRepository,
                       PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.administrateurRepository = administrateurRepository;
        this.professeurRepository = professeurRepository;
        this.candidatRepository = candidatRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerUser(RegisterRequest request) {
        if (utilisateurRepository.findByEmailConnexion(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé !");
        }

        Utilisateur newUtilisateur = new Utilisateur();
        newUtilisateur.setEmailConnexion(request.getEmail());
        newUtilisateur.setMotDePasse(passwordEncoder.encode(request.getPassword()));
        newUtilisateur.setDateCreation(LocalDateTime.now());

        // --- MODIFICATION : Rôle par défaut hardcodé pour la sécurité ---
        newUtilisateur.setTypeUtilisateur("CANDIDAT");

        Utilisateur savedUtilisateur = utilisateurRepository.save(newUtilisateur);

        // --- MODIFICATION : Création du Candidat par défaut ---
        Candidat candidat = new Candidat();
        candidat.setUtilisateur(savedUtilisateur);
        candidat.setDateInscription(LocalDate.now());
        candidat.setStatutCandidat("Actif");
        candidatRepository.save(candidat);

        return "Utilisateur " + request.getEmail() + " enregistré avec succès en tant que CANDIDAT.";
    }
}