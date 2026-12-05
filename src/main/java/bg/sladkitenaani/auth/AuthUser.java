package bg.sladkitenaani.auth;

import bg.sladkitenaani.user.Role;

import java.util.UUID;

public record AuthUser(UUID id, String email, Role role) {
}
