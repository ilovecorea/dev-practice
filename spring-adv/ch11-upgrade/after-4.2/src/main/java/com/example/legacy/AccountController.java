package com.example.legacy;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

    private final AccountRepository repository;
    private final AppProperties properties;

    public AccountController(AccountRepository repository, AppProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @PostMapping("/accounts")
    Account create(@Valid @RequestBody AccountRequest request) {
        return repository.save(new Account(request.owner()));
    }

    @GetMapping("/accounts")
    List<Account> list() {
        return repository.findAll();
    }

    @GetMapping("/bank-name")
    String bankName() {
        return properties.bankName();
    }
}
