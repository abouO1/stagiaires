package ci.formation.stagiaires.service;

import ci.formation.stagiaires.dto.UtilisateurModificationPartielleRequest;
import ci.formation.stagiaires.dto.UtilisateurModificationRequest;
import ci.formation.stagiaires.dto.UtilisateurResponse;
import ci.formation.stagiaires.entity.Utilisateur;
import ci.formation.stagiaires.enums.Role;
import ci.formation.stagiaires.exception.DernierAdministrateurException;
import ci.formation.stagiaires.exception.UsernameDejaUtiliseException;
import ci.formation.stagiaires.exception.UtilisateurIntrouvableException;
import ci.formation.stagiaires.exception.UtilisateurInvalideException;
import ci.formation.stagiaires.repository.UtilisateurRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
            throw new UsernameDejaUtiliseException(username);
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username);
        utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
        utilisateur.setRole(role);

        return utilisateurRepository.save(utilisateur);
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponse> lister() {

        return utilisateurRepository.findAll()
                .stream()
                .map(this::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse consulter(Long id) {

        return versResponse(trouverUtilisateur(id));
    }

    @Transactional
    public UtilisateurResponse modifier(
            Long id,
            UtilisateurModificationRequest request) {

        Utilisateur utilisateur = trouverUtilisateur(id);

        verifierUniciteUsername(request.username(), id);

        verifierDernierAdministrateur(
                utilisateur,
                request.role()
        );

        utilisateur.setUsername(request.username());
        utilisateur.setMotDePasse(
                passwordEncoder.encode(request.motDePasse())
        );
        utilisateur.setRole(request.role());

        return versResponse(utilisateurRepository.save(utilisateur));
    }

    @Transactional
    public UtilisateurResponse modifierPartiellement(
            Long id,
            UtilisateurModificationPartielleRequest request) {

        Utilisateur utilisateur = trouverUtilisateur(id);

        if (request.username() == null
                && request.motDePasse() == null
                && request.role() == null) {

            throw new UtilisateurInvalideException(
                    "Au moins un champ doit être fourni pour la modification."
            );
        }

        if (request.username() != null) {

            if (request.username().isBlank()) {
                throw new UtilisateurInvalideException(
                        "Le nom d'utilisateur ne peut pas être vide."
                );
            }

            if (request.username().length() > 50) {
                throw new UtilisateurInvalideException(
                        "Le nom d'utilisateur ne doit pas dépasser 50 caractères."
                );
            }

            verifierUniciteUsername(request.username(), id);
            utilisateur.setUsername(request.username());
        }

        if (request.motDePasse() != null) {

            if (request.motDePasse().isBlank()) {
                throw new UtilisateurInvalideException(
                        "Le mot de passe ne peut pas être vide."
                );
            }

            if (request.motDePasse().length() < 8) {
                throw new UtilisateurInvalideException(
                        "Le mot de passe doit contenir au moins 8 caractères."
                );
            }

            utilisateur.setMotDePasse(
                    passwordEncoder.encode(request.motDePasse())
            );
        }

        if (request.role() != null) {

            verifierDernierAdministrateur(
                    utilisateur,
                    request.role()
            );

            utilisateur.setRole(request.role());
        }

        return versResponse(utilisateurRepository.save(utilisateur));
    }

    @Transactional
    public void supprimer(Long id) {

        Utilisateur utilisateur = trouverUtilisateur(id);

        verifierDernierAdministrateur(utilisateur, null);

        utilisateurRepository.delete(utilisateur);
    }

    private void verifierUniciteUsername(String username, Long id) {

        if (utilisateurRepository.existsByUsernameAndIdNot(username, id)) {
            throw new UsernameDejaUtiliseException(username);
        }
    }

    private void verifierDernierAdministrateur(
            Utilisateur utilisateur,
            Role nouveauRole) {

        boolean estAdministrateur = utilisateur.getRole() == Role.ADMIN;

        boolean devientFormateur = nouveauRole == Role.FORMATEUR;

        boolean estSupprime = nouveauRole == null;

        if (estAdministrateur
                && (devientFormateur || estSupprime)
                && utilisateurRepository.countByRole(Role.ADMIN) <= 1) {

            throw new DernierAdministrateurException();
        }
    }

    private Utilisateur trouverUtilisateur(Long id) {

        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException(id));
    }

    private UtilisateurResponse versResponse(Utilisateur utilisateur) {

        return new UtilisateurResponse(
                utilisateur.getId(),
                utilisateur.getUsername(),
                utilisateur.getRole()
        );
    }
}
