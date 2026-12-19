package tn.projet.spring.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Public signup payload. There is intentionally no "role" field: every new account is a USER.
 * (An unknown "role" property sent by an old client is simply ignored.)
 */
public record SignupRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères") String password) {
}
