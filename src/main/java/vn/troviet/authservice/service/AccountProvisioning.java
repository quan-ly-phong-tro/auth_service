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
import vn.troviet.authservice.dto.request.CreateTenantAccountRequest;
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
    private final String phoneInput;
    private final boolean attachPhone;

    public AccountProvisioning(AccountRepository repository, PasswordEncoder encoder, Validator validator,
                               @Value("${account.email}") String email, @Value("${account.role}") Role role,
                               @Value("${account.phone:}") String phoneInput,
                               @Value("${account.attach-phone:false}") boolean attachPhone) {
        this.repository = repository;
        this.encoder = encoder;
        this.validator = validator;
        this.email = email.toLowerCase(Locale.ROOT);
        this.role = role;
        this.phoneInput = phoneInput.isBlank() ? null : phoneInput;
        this.attachPhone = attachPhone;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String password = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)).readLine();
        if (password == null || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !validator.validate(new CreateTenantAccountRequest(email, password, phoneInput)).isEmpty()) {
            throw new IllegalArgumentException("Provide a valid email and a password of at least 12 characters and at most 72 UTF-8 bytes.");
        }
        String phone = AccountPhone.normalize(phoneInput);
        if ((phoneInput != null || attachPhone) && phone == null) {
            throw new IllegalArgumentException("Provide a valid phone number with --account.phone.");
        }
        var existing = repository.findByEmail(email);
        if (attachPhone) {
            var account = existing.filter(value -> value.getRole() == role)
                    .filter(value -> encoder.matches(password, value.getPasswordHash()))
                    .orElseThrow(() -> new IllegalArgumentException("Account credentials or role do not match."));
            if (!phone.equals(account.getPhone())) {
                if (account.getPhone() != null || repository.findByPhone(phone).isPresent()
                        || repository.attachPhone(account.getId(), phone) != 1) {
                    throw new IllegalArgumentException("Cannot attach a phone that is already assigned or replace an existing phone.");
                }
            }
            System.out.println("ACCOUNT_ID=" + account.getId());
            return;
        }
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Account already exists.");
        }
        if (phone != null && repository.findByPhone(phone).isPresent()) {
            throw new IllegalArgumentException("Phone is already assigned to an account.");
        }
        var account = repository.save(new Account(email, phone, encoder.encode(password), role));
        System.out.println("ACCOUNT_ID=" + account.getId());
    }
}
