
package ci.formation.stagiaires.service;

import ci.formation.stagiaires.entity.Utilisateur;
import ci.formation.stagiaires.enums.Role;
import ci.formation.stagiaires.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Utilisateur creerUtilisateur(
            String username,
            String motDePasse,
            Role role) {

        if (utilisateurRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Ce nom d'utilisateur existe déjà.");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username);
        utilisateur.setMotDePasse(
                passwordEncoder.encode(motDePasse));
        utilisateur.setRole(role);

        return utilisateurRepository.save(utilisateur);
    }
}
