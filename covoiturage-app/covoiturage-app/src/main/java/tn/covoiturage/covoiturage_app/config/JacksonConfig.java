package tn.covoiturage.covoiturage_app.config;

// Jackson 3 (Spring Boot 4.1) sérialise LocalDateTime en ISO String par défaut.
// Aucune configuration supplémentaire nécessaire.
// Cette classe est conservée vide intentionnellement.

import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    // Pas de bean nécessaire - Spring Boot 4.1 + Jackson 3 gère les dates correctement
}
