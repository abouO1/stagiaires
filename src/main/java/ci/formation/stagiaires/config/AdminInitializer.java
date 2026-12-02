package ci.formation.stagiaires.config;

import ci.formation.stagiaires.entity.Utilisateur;
import ci.formation.stagiaires.enums.Role;
import ci.formation.stagiaires.repository.UtilisateurRepository;
import ci.formation.stagiaires.service.UtilisateurService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurService utilisateurService;

    @Value("${ADMIN_USERNAME}")
    private String adminUsername;

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    public AdminInitializer(
            UtilisateurRepository utilisateurRepository,
            UtilisateurService utilisateurService) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurService = utilisateurService;
    }

    @Override
    public void run(String... args) {

        if (adminUsername == null || adminUsername.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "Les identifiants de l'administrateur sont obligatoires.");
        }

        if (utilisateurRepository.existsByUsername(adminUsername)) {
            logger.info("Le compte administrateur existe déjà.");
            return;
        }

        Utilisateur administrateur =
                utilisateurService.creerUtilisateur(
                        adminUsername,
                        adminPassword,
                        Role.ADMIN
                );

        logger.info(
                "Compte administrateur initialisé : {}",
                administrateur.getUsername()
        );
    }
}
