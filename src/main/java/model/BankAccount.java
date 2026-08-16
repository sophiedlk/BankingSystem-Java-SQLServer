package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankAccount {

    private int accountId;
    private int accountNumber;
    private String ownerName;
    private BigDecimal balance;
    private LocalDateTime createdAt;

    public BankAccount() {
    }

    public BankAccount(
            int accountId,
            int accountNumber,
            String ownerName,
            BigDecimal balance,
            LocalDateTime createdAt) {

        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(int accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}