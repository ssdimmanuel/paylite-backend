package com.paysmart.controller;

import com.paysmart.model.LinkedBankAccount;
import com.paysmart.model.Transaction;
import com.paysmart.model.User;
import com.paysmart.repository.UserRepository;
import com.paysmart.service.WalletService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class WalletController {

    private final WalletService walletService;
    private final UserRepository userRepository;

    public WalletController(WalletService walletService, UserRepository userRepository) {
        this.walletService = walletService;
        this.userRepository = userRepository;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "paysmart-backend");
    }

    @GetMapping("/users")
    public List<User> listUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@Valid @RequestBody CreateUserRequest req) {
        return walletService.createUser(req.name(), req.phone(), req.handle(), req.passwordHash());
    }

    @GetMapping("/users/{userId}/banks")
    public List<LinkedBankAccount> listBankAccounts(@PathVariable UUID userId) {
        return walletService.getBankAccounts(userId);
    }

    @PostMapping("/users/{userId}/banks")
    @ResponseStatus(HttpStatus.CREATED)
    public LinkedBankAccount linkBankAccount(
            @PathVariable UUID userId,
            @Valid @RequestBody LinkBankRequest req
    ) {
        return walletService.linkBankAccount(
                userId,
                req.bankName(),
                req.accountLast4(),
                req.ifsc(),
                req.accountType(),
                req.initialBalancePaise(),
                req.source()
        );
    }

    @GetMapping("/users/{userId}/banks/{bankId}/balance")
    public Map<String, Object> checkBankBalance(@PathVariable UUID userId, @PathVariable UUID bankId) {
        LinkedBankAccount bank = walletService.checkBankBalance(userId, bankId);
        return Map.of(
                "bankAccountId", bank.getId(),
                "bankName", bank.getBankName(),
                "accountLast4", bank.getAccountLast4(),
                "balancePaise", bank.getBalancePaise(),
                "syncedAt", bank.getBalanceSyncedAt() != null ? bank.getBalanceSyncedAt().toString() : ""
        );
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction transfer(@Valid @RequestBody TransferRequest req) {
        return walletService.transferFunds(
                req.senderId(),
                req.receiverId(),
                req.amountPaise(),
                req.sourceType(),
                req.sourceBankAccountId(),
                req.note()
        );
    }

    @GetMapping("/users/{userId}/transactions")
    public List<Transaction> listTransactions(@PathVariable UUID userId) {
        return walletService.getTransactions(userId);
    }

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank String phone,
            @NotBlank String handle,
            @NotBlank String passwordHash
    ) {}

    public record LinkBankRequest(
            @NotBlank String bankName,
            @NotBlank String accountLast4,
            @NotBlank String ifsc,
            String accountType,
            @Min(0) long initialBalancePaise,
            String source
    ) {}

    public record TransferRequest(
            @NotNull UUID senderId,
            @NotNull UUID receiverId,
            @Min(1) long amountPaise,
            String sourceType,
            UUID sourceBankAccountId,
            String note
    ) {}
}
