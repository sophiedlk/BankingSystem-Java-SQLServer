package dao;

import model.BankAccount;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

public class BankAccountDAO {

    // =====================================================
    // CREATE ACCOUNT
    // =====================================================

    public BankAccount createAccount(
            String ownerName,
            String passwordHash)
            throws SQLException {

        int accountNumber =
                generateUniqueAccountNumber();

        String sql = """
                INSERT INTO BankAccounts
                (
                    AccountNumber,
                    OwnerName,
                    PasswordHash,
                    Balance
                )
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setInt(
                    1,
                    accountNumber
            );

            statement.setString(
                    2,
                    ownerName
            );

            statement.setString(
                    3,
                    passwordHash
            );

            statement.setBigDecimal(
                    4,
                    new BigDecimal("10000.00")
            );

            statement.executeUpdate();

            try (
                    ResultSet rs =
                            statement.getGeneratedKeys()
            ) {

                if (rs.next()) {

                    int accountId =
                            rs.getInt(1);

                    return findByAccountId(
                            accountId
                    );
                }
            }
        }

        throw new SQLException(
                "Account creation failed."
        );
    }

    // =====================================================
    // FIND ACCOUNT BY NUMBER
    // =====================================================

    public BankAccount findByAccountNumber(
            int accountNumber)
            throws SQLException {

        String sql = """
                SELECT
                    AccountID,
                    AccountNumber,
                    OwnerName,
                    Balance,
                    CreatedAt
                FROM BankAccounts
                WHERE AccountNumber = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    accountNumber
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    // =====================================================
    // FIND ACCOUNT BY ID
    // =====================================================

    public BankAccount findByAccountId(
            int accountId)
            throws SQLException {

        String sql = """
                SELECT
                    AccountID,
                    AccountNumber,
                    OwnerName,
                    Balance,
                    CreatedAt
                FROM BankAccounts
                WHERE AccountID = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    accountId
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    // =====================================================
    // GET PASSWORD HASH
    // =====================================================

    public String getPasswordHash(
            int accountNumber)
            throws SQLException {

        String sql = """
                SELECT PasswordHash
                FROM BankAccounts
                WHERE AccountNumber = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    accountNumber
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                if (rs.next()) {

                    return rs.getString(
                            "PasswordHash"
                    );
                }
            }
        }

        return null;
    }

    // =====================================================
    // GET CURRENT BALANCE
    // =====================================================

    public BigDecimal getBalance(
            int accountId)
            throws SQLException {

        String sql = """
                SELECT Balance
                FROM BankAccounts
                WHERE AccountID = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    accountId
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                if (rs.next()) {

                    return rs.getBigDecimal(
                            "Balance"
                    );
                }
            }
        }

        return null;
    }

    // =====================================================
    // DEPOSIT
    // =====================================================

    public void deposit(
            int accountId,
            BigDecimal amount)
            throws SQLException {

        String updateSql = """
                UPDATE BankAccounts
                SET Balance = Balance + ?
                WHERE AccountID = ?
                """;

        String transactionSql = """
                INSERT INTO BankTransactions
                (
                    AccountID,
                    TransactionType,
                    Amount,
                    Description
                )
                VALUES (?, 'DEPOSIT', ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection()
        ) {

            connection.setAutoCommit(false);

            try (
                    PreparedStatement update =
                            connection.prepareStatement(
                                    updateSql
                            );

                    PreparedStatement transaction =
                            connection.prepareStatement(
                                    transactionSql
                            )
            ) {

                update.setBigDecimal(
                        1,
                        amount
                );

                update.setInt(
                        2,
                        accountId
                );

                int affected =
                        update.executeUpdate();

                if (affected != 1) {

                    throw new SQLException(
                            "Deposit failed."
                    );
                }

                transaction.setInt(
                        1,
                        accountId
                );

                transaction.setBigDecimal(
                        2,
                        amount
                );

                transaction.setString(
                        3,
                        "Account balance deposit"
                );

                transaction.executeUpdate();

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();

                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // =====================================================
    // WITHDRAW
    // =====================================================

    public boolean withdraw(
            int accountId,
            BigDecimal amount)
            throws SQLException {

        String updateSql = """
                UPDATE BankAccounts
                SET Balance = Balance - ?
                WHERE AccountID = ?
                AND Balance >= ?
                """;

        String transactionSql = """
                INSERT INTO BankTransactions
                (
                    AccountID,
                    TransactionType,
                    Amount,
                    Description
                )
                VALUES (?, 'WITHDRAW', ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection()
        ) {

            connection.setAutoCommit(false);

            try (
                    PreparedStatement update =
                            connection.prepareStatement(
                                    updateSql
                            );

                    PreparedStatement transaction =
                            connection.prepareStatement(
                                    transactionSql
                            )
            ) {

                update.setBigDecimal(
                        1,
                        amount
                );

                update.setInt(
                        2,
                        accountId
                );

                update.setBigDecimal(
                        3,
                        amount
                );

                int affected =
                        update.executeUpdate();

                if (affected != 1) {

                    connection.rollback();

                    return false;
                }

                transaction.setInt(
                        1,
                        accountId
                );

                transaction.setBigDecimal(
                        2,
                        amount
                );

                transaction.setString(
                        3,
                        "Account withdrawal"
                );

                transaction.executeUpdate();

                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();

                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // =====================================================
    // TRANSFER
    // =====================================================

    public boolean transfer(
            int senderAccountId,
            int receiverAccountId,
            BigDecimal amount)
            throws SQLException {

        if (senderAccountId == receiverAccountId) {
            return false;
        }

        String withdrawSql = """
                UPDATE BankAccounts
                SET Balance = Balance - ?
                WHERE AccountID = ?
                AND Balance >= ?
                """;

        String depositSql = """
                UPDATE BankAccounts
                SET Balance = Balance + ?
                WHERE AccountID = ?
                """;

        String senderTransactionSql = """
                INSERT INTO BankTransactions
                (
                    AccountID,
                    TransactionType,
                    Amount,
                    RelatedAccountID,
                    Description
                )
                VALUES (?, 'TRANSFER_OUT', ?, ?, ?)
                """;

        String receiverTransactionSql = """
                INSERT INTO BankTransactions
                (
                    AccountID,
                    TransactionType,
                    Amount,
                    RelatedAccountID,
                    Description
                )
                VALUES (?, 'TRANSFER_IN', ?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection()
        ) {

            connection.setAutoCommit(false);

            try {

                // ==========================================
                // 1. Withdraw from sender
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        withdrawSql
                                )
                ) {

                    statement.setBigDecimal(
                            1,
                            amount
                    );

                    statement.setInt(
                            2,
                            senderAccountId
                    );

                    statement.setBigDecimal(
                            3,
                            amount
                    );

                    int affected =
                            statement.executeUpdate();

                    if (affected != 1) {

                        connection.rollback();

                        return false;
                    }
                }

                // ==========================================
                // 2. Deposit to receiver
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        depositSql
                                )
                ) {

                    statement.setBigDecimal(
                            1,
                            amount
                    );

                    statement.setInt(
                            2,
                            receiverAccountId
                    );

                    int affected =
                            statement.executeUpdate();

                    if (affected != 1) {

                        connection.rollback();

                        return false;
                    }
                }

                // ==========================================
                // 3. Sender transaction
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        senderTransactionSql
                                )
                ) {

                    statement.setInt(
                            1,
                            senderAccountId
                    );

                    statement.setBigDecimal(
                            2,
                            amount
                    );

                    statement.setInt(
                            3,
                            receiverAccountId
                    );

                    statement.setString(
                            4,
                            "Money transferred to another account"
                    );

                    statement.executeUpdate();
                }

                // ==========================================
                // 4. Receiver transaction
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        receiverTransactionSql
                                )
                ) {

                    statement.setInt(
                            1,
                            receiverAccountId
                    );

                    statement.setBigDecimal(
                            2,
                            amount
                    );

                    statement.setInt(
                            3,
                            senderAccountId
                    );

                    statement.setString(
                            4,
                            "Money received from another account"
                    );

                    statement.executeUpdate();
                }

                // ==========================================
                // COMMIT
                // ==========================================

                connection.commit();

                return true;

            } catch (SQLException e) {

                // ==========================================
                // ROLLBACK
                // ==========================================

                connection.rollback();

                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // =====================================================
    // PURCHASE RECHARGE - TRANSACTION
    // =====================================================

    public String purchaseRecharge(
            int accountId,
            String operator,
            BigDecimal amount,
            String rechargeCode)
            throws SQLException {

        String withdrawSql = """
                UPDATE BankAccounts
                SET Balance = Balance - ?
                WHERE AccountID = ?
                AND Balance >= ?
                """;

        String transactionSql = """
                INSERT INTO BankTransactions
                (
                    AccountID,
                    TransactionType,
                    Amount,
                    Description
                )
                VALUES (?, 'RECHARGE', ?, ?)
                """;

        String rechargeSql = """
                INSERT INTO RechargeTransactions
                (
                    AccountID,
                    OperatorName,
                    Amount,
                    RechargeCode
                )
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection()
        ) {

            connection.setAutoCommit(false);

            try {

                // ==========================================
                // 1. Withdraw recharge amount
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        withdrawSql
                                )
                ) {

                    statement.setBigDecimal(
                            1,
                            amount
                    );

                    statement.setInt(
                            2,
                            accountId
                    );

                    statement.setBigDecimal(
                            3,
                            amount
                    );

                    int affected =
                            statement.executeUpdate();

                    if (affected != 1) {

                        connection.rollback();

                        return null;
                    }
                }

                // ==========================================
                // 2. Save banking transaction
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        transactionSql
                                )
                ) {

                    statement.setInt(
                            1,
                            accountId
                    );

                    statement.setBigDecimal(
                            2,
                            amount
                    );

                    statement.setString(
                            3,
                            "Mobile recharge - " + operator
                    );

                    statement.executeUpdate();
                }

                // ==========================================
                // 3. Save recharge transaction
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        rechargeSql
                                )
                ) {

                    statement.setInt(
                            1,
                            accountId
                    );

                    statement.setString(
                            2,
                            operator
                    );

                    statement.setBigDecimal(
                            3,
                            amount
                    );

                    statement.setString(
                            4,
                            rechargeCode
                    );

                    statement.executeUpdate();
                }

                // ==========================================
                // COMMIT
                // ==========================================

                connection.commit();

                return rechargeCode;

            } catch (SQLException e) {

                // ==========================================
                // ROLLBACK
                // ==========================================

                connection.rollback();

                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // =====================================================
// DELETE ACCOUNT
// =====================================================

    public void deleteAccount(int accountId) throws SQLException {

        String deleteTransactionsSql = """
            DELETE FROM BankTransactions
            WHERE AccountID = ?
               OR RelatedAccountID = ?
            """;

        String deleteRechargeSql = """
            DELETE FROM RechargeTransactions
            WHERE AccountID = ?
            """;

        String deleteAccountSql = """
            DELETE FROM BankAccounts
            WHERE AccountID = ?
            """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection()
        ) {

            connection.setAutoCommit(false);

            try {

                // ==========================================
                // 1. Delete bank transactions
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        deleteTransactionsSql
                                )
                ) {

                    statement.setInt(1, accountId);
                    statement.setInt(2, accountId);

                    statement.executeUpdate();
                }

                // ==========================================
                // 2. Delete recharge transactions
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        deleteRechargeSql
                                )
                ) {

                    statement.setInt(1, accountId);

                    statement.executeUpdate();
                }

                // ==========================================
                // 3. Delete bank account
                // ==========================================

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        deleteAccountSql
                                )
                ) {

                    statement.setInt(1, accountId);

                    int affected =
                            statement.executeUpdate();

                    if (affected != 1) {

                        throw new SQLException(
                                "Account deletion failed."
                        );
                    }
                }

                // ==========================================
                // COMMIT
                // ==========================================

                connection.commit();

            } catch (SQLException e) {

                // ==========================================
                // ROLLBACK
                // ==========================================

                connection.rollback();

                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }
    // =====================================================
    // GENERATE UNIQUE ACCOUNT NUMBER
    // =====================================================

    private int generateUniqueAccountNumber()
            throws SQLException {

        while (true) {

            int accountNumber =
                    ThreadLocalRandom.current()
                            .nextInt(
                                    1000,
                                    10000
                            );

            String sql = """
                    SELECT COUNT(*)
                    FROM BankAccounts
                    WHERE AccountNumber = ?
                    """;

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        accountNumber
                );

                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    rs.next();

                    if (rs.getInt(1) == 0) {

                        return accountNumber;
                    }
                }
            }
        }
    }

    // =====================================================
    // RESULT SET MAPPER
    // =====================================================

    private BankAccount mapResultSet(
            ResultSet rs)
            throws SQLException {

        int accountId =
                rs.getInt("AccountID");

        int accountNumber =
                rs.getInt("AccountNumber");

        String ownerName =
                rs.getString("OwnerName");

        BigDecimal balance =
                rs.getBigDecimal("Balance");

        Timestamp timestamp =
                rs.getTimestamp("CreatedAt");

        LocalDateTime createdAt =
                timestamp != null
                        ? timestamp.toLocalDateTime()
                        : null;

        return new BankAccount(
                accountId,
                accountNumber,
                ownerName,
                balance,
                createdAt
        );
    }
}