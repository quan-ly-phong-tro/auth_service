package vn.troviet.authservice.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.troviet.authservice.dto.request.LoginRequest;
import vn.troviet.authservice.entity.Account;
import vn.troviet.authservice.enums.Role;
import vn.troviet.authservice.repository.AccountRepository;

@Component
@Profile("provision")
public class AccountProvisioning implements ApplicationRunner {

    private final AccountRepository repository;
    private final PasswordEncoder encoder;
    private final Validator validator;
    private final String email;
    private final Role role;

    public AccountProvisioning(AccountRepository repository, PasswordEncoder encoder, Validator validator,
                               @Value("${account.email}") String email, @Value("${account.role}") Role role) {
        this.repository = repository;
        this.encoder = encoder;
        this.validator = validator;
        this.email = email.toLowerCase(Locale.ROOT);
        this.role = role;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String password = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();
        if (password == null || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !validator.validate(new LoginRequest(email, password)).isEmpty()) {
            throw new IllegalArgumentException("Provide a valid email and a password of at least 12 characters and at most 72 UTF-8 bytes.");
        }
        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Account already exists.");
        }
        var account = repository.save(new Account(email, encoder.encode(password), role));
        System.out.println("ACCOUNT_ID=" + account.getId());
    }
}
