package com.foundit.foundit.config;

import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.RoleUtilisateur;
import com.foundit.foundit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// cree le compte admin au demarrage, s'il n'existe pas encore
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${foundit.admin.email:}")
    private String email;

    @Value("${foundit.admin.password:}")
    private String motDePasse;

    @Override
    public void run(String... args) {
        if (email.isBlank() || motDePasse.isBlank() || utilisateurRepository.existsByEmail(email)) {
            return;
        }
        Utilisateur admin = new Utilisateur();
        admin.setNom("Admin");
        admin.setPrenom("FoundIt");
        admin.setEmail(email);
        admin.setMotDePasse(passwordEncoder.encode(motDePasse));
        admin.setRole(RoleUtilisateur.ADMIN);
        utilisateurRepository.save(admin);
    }
}
