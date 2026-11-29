package com.gym.management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gymManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("GymFlow API")
                        .description("""
                                API REST de gestion de salle de sport.

                                Elle couvre l'administration (sports, salles, formules, utilisateurs,
                                coachs et séances), la réception (membres, abonnements, réservations,
                                check-in/check-out), le suivi du personnel et les rapports.

                                Les pages HTML (Thymeleaf) ne sont pas documentées ici : seules les
                                routes `/api/**` sont exposées.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("GymFlow")
                                .email("manager@gym.ma"))
                        .license(new License()
                                .name("MIT")));
    }
}
