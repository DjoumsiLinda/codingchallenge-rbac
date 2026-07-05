package com.globalside.codingchallenge.rbac.config;


import com.globalside.codingchallenge.rbac.exception.CustomAccessDeniedHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// SecurityConfig.
@Configuration
public class SecurityConfig {

    /**
     * Erstellt zwei Benutzer, die im Arbeitsspeicher gespeichert werden.
     * Diese Benutzer dienen der Basic Authentication.
     */
    @Bean
    public InMemoryUserDetailsManager users(PasswordEncoder encoder) {
        // Erstellt einen Administrator mit der Rolle ADMIN. Passwort wird verschlüsselt gespeichert.
        UserDetails adminRole = User.builder()
                .username("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        // Erstellt einen normalen Benutzer mit der Rolle USER. Passwort wird verschlüsselt gespeichert.
        UserDetails userRole = User.builder()
                .username("user")
                .password(encoder.encode("user123"))
                .roles("USER")
                .build();

        // Speichert beide Benutzer im In-Memory-User-Store.
        return new InMemoryUserDetailsManager(adminRole, userRole);
    }

    /**
     * PasswordEncoder zum Verschlüsseln der Passwörter.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    /**
     * Definiert die Sicherheitsregeln der Anwendung.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // Definiert die Zugriffsrechte für die einzelnen HTTP-Methoden.
                .authorizeHttpRequests(auth -> auth
                        // USER und ADMIN dürfen alle GET-Anfragen auf /products ausführen.
                        .requestMatchers(HttpMethod.GET, "/products/**")
                        .hasAnyRole("USER", "ADMIN")

                        // Nur ADMIN darf schreiben
                        .requestMatchers(HttpMethod.POST, "/products/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/products/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/products/**")
                        .hasRole("ADMIN")

                        // Alle anderen Endpunkte erfordern mindestens eine Anmeldung.
                        .anyRequest().authenticated()
                )

                // Aktiviert HTTP Basic Authentication.
                // Benutzername und Passwort werden über den Authorization-Header übertragen.
                .httpBasic(Customizer.withDefaults())
                // Legt fest, welcher Handler bei fehlenden Berechtigungen
                // (HTTP 403 Forbidden) verwendet wird.
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(new CustomAccessDeniedHandler())
                );

        return http.build();
    }
}
