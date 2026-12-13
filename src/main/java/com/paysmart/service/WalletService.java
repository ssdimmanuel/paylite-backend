package com.paysmart.service;

import com.paysmart.model.LinkedBankAccount;
import com.paysmart.model.Transaction;
import com.paysmart.model.User;
import com.paysmart.repository.LinkedBankAccountRepository;
import com.paysmart.repository.TransactionRepository;
import com.paysmart.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class WalletService {

    private final UserRepository userRepository;
    private final LinkedBankAccountRepository bankRepository;
    private final TransactionRepository txRepository;

    public WalletService(
            UserRepository userRepository,
            LinkedBankAccountRepository bankRepository,
            TransactionRepository txRepository
    ) {
        this.userRepository = userRepository;
        this.bankRepository = bankRepository;
        this.txRepository = txRepository;
    }

    @Transactional
    public User createUser(String name, String phone, String handle, String passwordHash) {
        if (userRepository.findByPhone(phone).isPresent() || userRepository.findByHandle(handle).isPresent()) {
            throw new IllegalStateException("An account with that phone or handle already exists.");
        }
        User user = new User();
        user.setName(name.trim());
        user.setPhone(phone.trim());
        user.setHandle(handle.trim().toLowerCase());
        user.setPasswordHash(passwordHash);
        user.setWalletBalancePaise(100_000L); // ₹1,000 welcome balance
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<LinkedBankAccount> getBankAccounts(UUID userId) {
        return bankRepository.findByUserIdOrderByPrimaryAccountDescCreatedAtAsc(userId);
    }

    @Transactional(readOnly = true)
    public LinkedBankAccount checkBankBalance(UUID userId, UUID bankAccountId) {
        LinkedBankAccount bank = bankRepository.findById(bankAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Bank account not found."));
        if (!bank.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Bank account does not belong to this user.");
        }
        return bank;
    }

    @Transactional
    public LinkedBankAccount linkBankAccount(
            UUID userId,
            String bankName,
            String accountLast4,
            String ifsc,
            String accountType,
            long initialBalancePaise,
            String source
    ) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        boolean isFirst = bankRepository.findByUserIdOrderByPrimaryAccountDescCreatedAtAsc(userId).isEmpty();

        LinkedBankAccount bank = new LinkedBankAccount();
        bank.setUserId(userId);
        bank.setBankName(bankName.trim());
        bank.setShortCode(makeShortCode(bankName));
        bank.setAccountLast4(accountLast4);
        bank.setIfsc(ifsc.trim().toUpperCase());
        bank.setAccountType(accountType == null || accountType.isBlank() ? "Savings" : accountType);
        bank.setBalancePaise(Math.max(0L, initialBalancePaise));
        bank.setBalanceSyncedAt(OffsetDateTime.now());
        bank.setPrimaryAccount(isFirst);
        bank.setSource(source == null ? "MANUAL" : source);
        return bankRepository.save(bank);
    }

    @Transactional
    public Transaction transferFunds(
            UUID senderId,
            UUID receiverId,
            long amountPaise,
            String sourceType,
            UUID sourceBankAccountId,
            String note
    ) {
        if (amountPaise <= 0 || amountPaise > 10_000_000L) {
            throw new IllegalArgumentException("Transfer amount must be between ₹0.01 and ₹1,00,000.");
        }
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("You cannot transfer funds to yourself.");
        }

        // Lock users in deterministic UUID order to prevent deadlocks
        boolean senderFirst = senderId.compareTo(receiverId) < 0;
        User first = userRepository.findByIdForUpdate(senderFirst ? senderId : receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        User second = userRepository.findByIdForUpdate(senderFirst ? receiverId : senderId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));

        User sender = senderFirst ? first : second;
        User receiver = senderFirst ? second : first;

        String paymentMethod;
        if ("BANK".equalsIgnoreCase(sourceType)) {
            if (sourceBankAccountId == null) {
                throw new IllegalArgumentException("sourceBankAccountId is required for BANK transfers.");
            }
            LinkedBankAccount bank = bankRepository.findByIdForUpdate(sourceBankAccountId)
                    .orElseThrow(() -> new IllegalArgumentException("Source bank account not found."));
            if (!bank.getUserId().equals(senderId)) {
                throw new IllegalArgumentException("Source bank account does not belong to sender.");
            }
            if (bank.getBalancePaise() < amountPaise) {
                throw new IllegalArgumentException("Insufficient bank account balance.");
            }
            bank.setBalancePaise(bank.getBalancePaise() - amountPaise);
            bankRepository.save(bank);
            paymentMethod = bank.getBankName() + " ••" + bank.getAccountLast4();
        } else {
            if (sender.getWalletBalancePaise() < amountPaise) {
                throw new IllegalArgumentException("Insufficient PaySmart Wallet balance.");
            }
            sender.setWalletBalancePaise(sender.getWalletBalancePaise() - amountPaise);
            userRepository.save(sender);
            paymentMethod = "PaySmart Wallet";
        }

        receiver.setWalletBalancePaise(receiver.getWalletBalancePaise() + amountPaise);
        userRepository.save(receiver);

        Transaction tx = new Transaction();
        tx.setReferenceId("PS" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        tx.setType("TRANSFER");
        tx.setSenderId(senderId);
        tx.setReceiverId(receiverId);
        tx.setSourceBankAccountId("BANK".equalsIgnoreCase(sourceType) ? sourceBankAccountId : null);
        tx.setPaymentMethod(paymentMethod);
        tx.setAmountPaise(amountPaise);
        tx.setNote(note == null ? "" : note.trim());
        tx.setStatus("SUCCESS");
        return txRepository.save(tx);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactions(UUID userId) {
        return txRepository.findAllForUser(userId);
    }

    private String makeShortCode(String bankName) {
        String[] words = bankName.trim().split("\\s+");
        if (words.length >= 2) {
            return ("" + words[0].charAt(0) + words[1].charAt(0)).toUpperCase();
        }
        return bankName.trim().substring(0, Math.min(2, bankName.trim().length())).toUpperCase();
    }
}
