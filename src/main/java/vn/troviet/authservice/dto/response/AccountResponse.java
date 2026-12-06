package vn.troviet.authservice.dto.response;

import java.util.UUID;

import vn.troviet.authservice.enums.Role;

public record AccountResponse(UUID id, String email, Role role) {
}
