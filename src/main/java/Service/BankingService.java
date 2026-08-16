package service;

import dao.BankAccountDAO;
import model.BankAccount;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;

public class BankingService {

    private final BankAccountDAO bankAccountDAO;

    public BankingService() {

        bankAccountDAO =
                new BankAccountDAO();
    }

    // =====================================================
    // CREATE ACCOUNT
    // =====================================================

    public BankAccount createAccount(
            String owner,
            String password)
            throws SQLException {

        String passwordHash =
                hashPassword(password);

        return bankAccountDAO.createAccount(
                owner,
                passwordHash
        );
    }

    // =====================================================
    // LOGIN
    // =====================================================

    public BankAccount login(
            int accountNumber,
            String password)
            throws SQLException {

        BankAccount account =
                bankAccountDAO.findByAccountNumber(
                        accountNumber
                );

        if (account == null) {
            return null;
        }

        String storedHash =
                bankAccountDAO.getPasswordHash(
                        accountNumber
                );

        if (storedHash == null) {
            return null;
        }

        String enteredHash =
                hashPassword(password);

        if (!storedHash.equals(enteredHash)) {
            return null;
        }

        return account;
    }

    // =====================================================
    // FIND ACCOUNT
    // =====================================================

    public BankAccount findAccount(
            int accountNumber)
            throws SQLException {

        return bankAccountDAO.findByAccountNumber(
                accountNumber
        );
    }

    // =====================================================
    // REFRESH BALANCE
    // =====================================================

    public BigDecimal getCurrentBalance(
            BankAccount account)
            throws SQLException {

        return bankAccountDAO.getBalance(
                account.getAccountId()
        );
    }

    // =====================================================
    // DEPOSIT
    // =====================================================

    public void deposit(
            BankAccount account,
            BigDecimal amount)
            throws SQLException {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Deposit amount must be positive."
            );
        }

        bankAccountDAO.deposit(
                account.getAccountId(),
                amount
        );
    }

    // =====================================================
    // WITHDRAW
    // =====================================================

    public boolean withdraw(
            BankAccount account,
            BigDecimal amount)
            throws SQLException {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            return false;
        }

        return bankAccountDAO.withdraw(
                account.getAccountId(),
                amount
        );
    }

    // =====================================================
    // TRANSFER
    // =====================================================

    public boolean transfer(
            BankAccount sender,
            BankAccount receiver,
            BigDecimal amount)
            throws SQLException {

        if (sender == null ||
                receiver == null) {

            return false;
        }

        if (sender.getAccountId()
                == receiver.getAccountId()) {

            return false;
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            return false;
        }

        return bankAccountDAO.transfer(
                sender.getAccountId(),
                receiver.getAccountId(),
                amount
        );
    }

    // =====================================================
    // DELETE ACCOUNT
    // =====================================================

    public void deleteAccount(
            BankAccount account)
            throws SQLException {

        if (account == null) {
            return;
        }

        bankAccountDAO.deleteAccount(
                account.getAccountId()
        );
    }

    // =====================================================
    // PURCHASE RECHARGE
    // =====================================================

    public String purchaseRecharge(
            BankAccount account,
            String operator,
            BigDecimal amount)
            throws SQLException {

        if (account == null ||
                operator == null ||
                operator.isBlank() ||
                amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            return null;
        }

        /*
         * The DAO handles the complete operation
         * as one database transaction:
         *
         * 1. Withdraw money
         * 2. Generate recharge code
         * 3. Save recharge transaction
         * 4. COMMIT
         *
         * If anything fails:
         * ROLLBACK
         */

        return bankAccountDAO.purchaseRecharge(
                account.getAccountId(),
                operator,
                amount,
                generateRechargeCode()
        );
    }

    // =====================================================
    // PASSWORD HASH
    // =====================================================

    private String hashPassword(
            String password) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256"
                    );

            byte[] hash =
                    digest.digest(
                            password.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder hex =
                    new StringBuilder();

            for (byte b : hash) {

                String hexValue =
                        Integer.toHexString(
                                0xff & b
                        );

                if (hexValue.length() == 1) {
                    hex.append('0');
                }

                hex.append(hexValue);
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException(
                    "SHA-256 algorithm not available.",
                    e
            );
        }
    }

    // =====================================================
    // RECHARGE CODE
    // =====================================================

    private String generateRechargeCode() {

        StringBuilder code =
                new StringBuilder();

        for (int i = 0; i < 20; i++) {

            code.append(
                    ThreadLocalRandom.current()
                            .nextInt(0, 10)
            );
        }

        return code.toString();
    }
}