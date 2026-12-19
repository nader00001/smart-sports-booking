package tn.projet.spring.Dto;

import tn.projet.spring.Models.User;

/** Public view of a user (no password hash). */
public record UserResponse(Long id, String email, String nom, String prenom, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getNom(), user.getPrenom(), user.getRole().name());
    }
}
