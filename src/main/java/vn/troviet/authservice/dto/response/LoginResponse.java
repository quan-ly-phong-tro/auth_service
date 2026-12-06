package vn.troviet.authservice.dto.response;

public record LoginResponse(String accessToken, String tokenType, long expiresIn, AccountResponse account) {
}
