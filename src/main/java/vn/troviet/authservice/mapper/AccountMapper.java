package vn.troviet.authservice.mapper;

import org.springframework.stereotype.Component;
import vn.troviet.authservice.dto.response.AccountResponse;
import vn.troviet.authservice.entity.Account;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        return new AccountResponse(account.getId(), account.getEmail(), account.getRole());
    }
}
