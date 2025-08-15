package com.OpenExam.openExam.controller;

import com.OpenExam.openExam.dto.LoginRequest;
import com.OpenExam.openExam.dto.LoginResponse;
import com.OpenExam.openExam.dto.RegisterRequest; // Le DTO RegisterRequest est maintenant mis à jour
import com.OpenExam.openExam.security.jwt.JwtUtil;
import com.OpenExam.openExam.service.AuthService; // Le service AuthService est maintenant mis à jour
import com.OpenExam.openExam.service.CustomUserDetailsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@CrossOrigin(origins = "http://localhost:4200", maxAge = 3600)
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;

    public AuthController(AuthService authService,
                          AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          CustomUserDetailsService customUserDetailsService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.customUserDetailsService = customUserDetailsService;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return errors;
    }

    // Endpoint pour l'enregistrement des utilisateurs
    @PostMapping("/signup")
    public ResponseEntity<String> registerUser(@RequestBody @Valid RegisterRequest request) {
        // La validation du codeEtablissement pour l'ADMINISTRATEUR est maintenant déplacée
        // dans le AuthService, car c'est là que l'entité Administrateur est créée
        // et que la logique de gestion des valeurs par défaut pour les autres rôles est.
        // On n'a donc plus besoin de cette vérification explicite ici dans le contrôleur.

        try {
            // Le service registerUser va maintenant gérer la création de l'Utilisateur
            // et de l'entité spécifique (Administrateur, Professeur, Candidat)
            // avec les valeurs par défaut ou en utilisant le codeEtablissement si fourni pour l'Admin.
            String message = authService.registerUser(request);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            // Capture les RuntimeException levées par le AuthService (ex: Email déjà utilisé, Code établissement manquant)
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint pour l'authentification JWT
    @PostMapping("/signin")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody @Valid LoginRequest authenticationRequest) throws Exception {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authenticationRequest.getEmail(), authenticationRequest.getPassword())
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Identifiants invalides !");
        }

        final UserDetails userDetails = customUserDetailsService
                .loadUserByUsername(authenticationRequest.getEmail());

        final String jwt = jwtUtil.generateToken(userDetails);

        String userType = userDetails.getAuthorities().stream()
                .filter(a -> a.getAuthority().startsWith("ROLE_"))
                .findFirst()
                .map(a -> a.getAuthority().substring(5)) // Enlève le préfixe "ROLE_"
                .orElse("UNKNOWN"); // Type par défaut si aucun rôle ne correspond

        return ResponseEntity.ok(new LoginResponse(jwt, "Authentification réussie", userType));
    }


    @GetMapping("/home")
    public String showHomePage() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserName = authentication.getName();
        return "Bienvenue sur la page d'accueil, " + currentUserName + " ! Vous êtes connecté.";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "Bienvenue, Administrateur ! Vous avez accès aux fonctionnalités d'administration.";
    }

    @GetMapping("/professeur/dashboard")
    public String professeurDashboard() {
        return "Bienvenue, Professeur ! Vous avez accès aux fonctionnalités des professeurs.";
    }

    @GetMapping("/candidat/dashboard")
    public String candidatDashboard() {
        return "Bienvenue, Candidat ! Vous avez accès aux fonctionnalités des candidats.";
    }

}