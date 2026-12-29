package com.awd.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Inscription et login passent par la gateway, qui est la seule a parler a Keycloak.
 * register : utilisateur-service enregistre en base, puis la gateway cree le compte dans Keycloak.
 * login    : utilisateur-service verifie email + mot de passe en base, puis Keycloak genere le JWT.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    public record RegisterRequest(String firstName, String lastName, String email, String password, String role) {}
    public record LoginRequest(String email, String password) {}

    private final WebClient users;      // lb://utilisateur-service, trouve par Eureka
    private final WebClient keycloak;
    private final String realm;
    private final String adminUsername;
    private final String adminPassword;

    public AuthController(@LoadBalanced WebClient.Builder loadBalanced,
                          @Value("${keycloak.url}") String keycloakUrl,
                          @Value("${keycloak.realm}") String realm,
                          @Value("${keycloak.admin.username}") String adminUsername,
                          @Value("${keycloak.admin.password}") String adminPassword) {
        this.users = loadBalanced.baseUrl("http://utilisateur-service").build();
        this.keycloak = WebClient.create(keycloakUrl);
        this.realm = realm;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<Map>> register(@RequestBody RegisterRequest req) {
        return users.post().uri("/api/users")
                .bodyValue(req)
                .retrieve()
                .toEntity(Map.class)
                .flatMap(saved -> creerDansKeycloak(req)
                        .thenReturn(ResponseEntity.status(saved.getStatusCode()).body(saved.getBody())));
    }

    @PostMapping("/login")
    public Mono<Map<String, Object>> login(@RequestBody LoginRequest req) {
        return users.post().uri("/api/users/login")          // 1) l'utilisateur existe en base ?
                .bodyValue(req)
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(user -> keycloak.post()               // 2) Keycloak genere son JWT
                        .uri("/realms/" + realm + "/protocol/openid-connect/token")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(BodyInserters.fromFormData("grant_type", "password")
                                .with("client_id", "frontend")
                                .with("username", req.email())
                                .with("password", req.password()))
                        .retrieve()
                        .bodyToMono(Map.class)
                        .map(token -> Map.<String, Object>of(   // 3) on renvoie le JWT a l'utilisateur
                                "user", user,
                                "accessToken", token.get("access_token"),
                                "tokenType", "Bearer",
                                "expiresIn", token.get("expires_in"))));
    }

    /** Erreur d'un service (409 email deja utilise, 401 mauvais mot de passe...) : meme code renvoye. */
    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<String> erreur(WebClientResponseException e) {
        return ResponseEntity.status(e.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(e.getResponseBodyAsString());
    }

    private Mono<Void> creerDansKeycloak(RegisterRequest req) {
        Map<String, Object> compte = Map.of(
                "username", req.email(),
                "email", req.email(),
                "firstName", req.firstName(),
                "lastName", req.lastName(),
                "enabled", true,
                "emailVerified", true,
                "credentials", List.of(Map.of("type", "password", "value", req.password(), "temporary", false)));
        return adminToken()
                .flatMap(token -> keycloak.post()
                        .uri("/admin/realms/" + realm + "/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(compte)
                        .retrieve()
                        .toBodilessEntity())
                .onErrorResume(WebClientResponseException.Conflict.class, e -> Mono.empty())   // deja dans Keycloak
                .then();
    }

    /** Token de l'administrateur Keycloak (realm master) pour creer le compte. */
    private Mono<String> adminToken() {
        return keycloak.post()
                .uri("/realms/master/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "password")
                        .with("client_id", "admin-cli")
                        .with("username", adminUsername)
                        .with("password", adminPassword))
                .retrieve()
                .bodyToMono(Map.class)
                .map(t -> (String) t.get("access_token"));
    }
}