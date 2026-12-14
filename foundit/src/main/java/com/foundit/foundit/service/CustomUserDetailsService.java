package com.foundit.foundit.service;

import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.RoleUtilisateur;
import com.foundit.foundit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("Utilisateur introuvable : "+email));

        String role=(utilisateur.getRole()==RoleUtilisateur.ADMIN) ? "ADMIN":"USER";

        return org.springframework.security.core.userdetails.User.withUsername(utilisateur.getEmail()).
                password(utilisateur.getMotDePasse()).roles(role).build();
    }
}