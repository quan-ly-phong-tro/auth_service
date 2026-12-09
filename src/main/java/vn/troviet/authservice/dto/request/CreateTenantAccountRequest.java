package vn.troviet.authservice.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTenantAccountRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 12, max = 72) String password,
        @Size(max = 32) String phone
) {
    @Override
    public String toString() {
        return "CreateTenantAccountRequest[password=REDACTED]";
    }
}
