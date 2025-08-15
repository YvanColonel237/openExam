package com.OpenExam.openExam.service;

import com.OpenExam.openExam.modeles.Utilisateur; // Ancien Compte
import com.OpenExam.openExam.repository.UtilisateurRepository; // Ancien UtilisateursRepository
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository; // Renommé de compteRepository

    // Les dépôts spécifiques aux rôles (AdministrateurRepository, ProfesseurRepository, CandidatRepository)
    // ne sont plus nécessaires directement ici pour la détermination du rôle,
    // car le typeUtilisateur est dans l'entité Utilisateur.
    // Vous pouvez les injecter si vous en avez besoin pour d'autres logiques dans ce service,
    // mais pas pour la simple détermination des rôles ici.
    // private final AdministrateurRepository administrateurRepository;
    // private final ProfesseurRepository professeurRepository; // Renommé de EnseignantRepository
    // private final CandidatRepository candidatRepository; // Renommé de UtilisateurRepository

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
        // this.administrateurRepository = administrateurRepository;
        // this.professeurRepository = professeurRepository;
        // this.candidatRepository = candidatRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Le 'username' est l'email de connexion (email_connexion)
        Optional<Utilisateur> utilisateurOptional = utilisateurRepository.findByEmailConnexion(username);

        if (utilisateurOptional.isEmpty()) {
            throw new UsernameNotFoundException("Utilisateur non trouvé avec l'email: " + username);
        }

        Utilisateur utilisateur = utilisateurOptional.get();
        List<GrantedAuthority> authorities = new ArrayList<>();

        // Déterminer le rôle basé sur le typeUtilisateur de l'entité Utilisateur
        String userType = utilisateur.getTypeUtilisateur();
        if (userType != null) {
            switch (userType.toUpperCase()) {
                case "ADMINISTRATEUR":
                    authorities.add(new SimpleGrantedAuthority("ROLE_ADMINISTRATEUR"));
                    break;
                case "PROFESSEUR": // Renommé
                    authorities.add(new SimpleGrantedAuthority("ROLE_PROFESSEUR"));
                    break;
                case "CANDIDAT": // Renommé
                    authorities.add(new SimpleGrantedAuthority("ROLE_CANDIDAT"));
                    break;
                default:
                    throw new UsernameNotFoundException("Type d'utilisateur non valide ou rôle non trouvé pour l'utilisateur: " + username);
            }
        }

        if (authorities.isEmpty()) {
            throw new UsernameNotFoundException("Aucun rôle assigné pour l'utilisateur: " + username);
        }

        // Retourne un objet UserDetails avec l'email de connexion, le mot de passe haché et les rôles
        return new User(utilisateur.getEmailConnexion(), utilisateur.getMotDePasse(), authorities);
    }
}