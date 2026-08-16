import model.BankAccount;
import service.BankingService;
import util.InputValidator;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final BankingService bankingService =
            new BankingService();

    public static void main(String[] args) {

        boolean running = true;

        while (running) {

            printMainMenu();

            int choice = readInt();

            switch (choice) {

                case 1:
                    createAccount();
                    break;

                case 2:
                    login();
                    break;

                case 3:

                    System.out.println();
                    System.out.println(
                            "Thank you for using Banking System."
                    );

                    running = false;
                    break;

                default:

                    System.out.println(
                            "Invalid option."
                    );
            }
        }

        scanner.close();
    }

    // =====================================================
    // MAIN MENU
    // =====================================================

    private static void printMainMenu() {

        System.out.println();
        System.out.println(
                "======================================"
        );

        System.out.println(
                "          BANKING SYSTEM"
        );

        System.out.println(
                "======================================"
        );

        System.out.println(
                "1. Create Bank Account"
        );

        System.out.println(
                "2. Login"
        );

        System.out.println(
                "3. Exit"
        );

        System.out.print(
                "Choose an option: "
        );
    }

    // =====================================================
    // CREATE ACCOUNT
    // =====================================================

    private static void createAccount() {

        System.out.println();
        System.out.println(
                "========== CREATE ACCOUNT =========="
        );

        String owner;

        while (true) {

            System.out.print(
                    "Enter full name (0 to return): "
            );

            owner = scanner.nextLine().trim();

            if (owner.equals("0")) {
                return;
            }

            if (InputValidator.isValidFullName(owner)) {
                break;
            }

            System.out.println(
                    "Invalid full name."
            );

            System.out.println(
                    "Use English letters and enter first and last name."
            );
        }

        String password;

        while (true) {

            System.out.print(
                    "Enter password (0 to return): "
            );

            password = scanner.nextLine();

            if (password.equals("0")) {
                return;
            }

            if (InputValidator.isValidPassword(password)) {
                break;
            }

            System.out.println(
                    "Password must contain:"
            );

            System.out.println(
                    "- At least 6 characters"
            );

            System.out.println(
                    "- At least one English letter"
            );

            System.out.println(
                    "- At least one number"
            );
        }

        try {

            BankAccount account =
                    bankingService.createAccount(
                            owner,
                            password
                    );

            System.out.println();
            System.out.println(
                    "Account created successfully!"
            );

            System.out.println(
                    "Account number: "
                            + account.getAccountNumber()
            );

            System.out.println(
                    "Initial balance: $"
                            + account.getBalance()
            );

        } catch (SQLException e) {

            System.out.println(
                    "Database error: "
                            + e.getMessage()
            );
        }

        pause();
    }

    // =====================================================
    // LOGIN
    // =====================================================

    private static void login() {

        System.out.println();
        System.out.println(
                "============== LOGIN =============="
        );

        while (true) {

            System.out.print(
                    "Enter account number (0 to return): "
            );

            int accountNumber = readInt();

            if (accountNumber == 0) {
                return;
            }

            String password = readPassword();

            try {

                BankAccount account =
                        bankingService.login(
                                accountNumber,
                                password
                        );

                if (account == null) {

                    System.out.println(
                            "Invalid account number or password."
                    );

                    continue;
                }

                System.out.println();
                System.out.println(
                        "Login successful!"
                );

                System.out.println(
                        "Welcome "
                                + account.getOwnerName()
                                + "!"
                );

                accountManagement(account);

                return;

            } catch (SQLException e) {

                System.out.println(
                        "Database error: "
                                + e.getMessage()
                );

                return;
            }
        }
    }

    private static String readPassword() {

        System.out.print(
                "Enter password: "
        );

        return scanner.nextLine();
    }

    // =====================================================
    // ACCOUNT MANAGEMENT
    // =====================================================

    private static void accountManagement(
            BankAccount account) {

        boolean loggedIn = true;

        while (loggedIn) {

            try {

                /*
                 * Always refresh the account from the database.
                 * This guarantees that the displayed balance
                 * is the latest value stored in SQL Server.
                 */

                BankAccount currentAccount =
                        bankingService.findAccount(
                                account.getAccountNumber()
                        );

                if (currentAccount == null) {

                    System.out.println(
                            "Account no longer exists."
                    );

                    return;
                }

                account = currentAccount;

                System.out.println();
                System.out.println(
                        "======================================"
                );

                System.out.println(
                        "         ACCOUNT MANAGEMENT"
                );

                System.out.println(
                        "======================================"
                );

                System.out.println(
                        "Owner: "
                                + account.getOwnerName()
                );

                System.out.println(
                        "Account Number: "
                                + account.getAccountNumber()
                );

                System.out.println(
                        "Balance: $"
                                + account.getBalance()
                );

                System.out.println();

                System.out.println(
                        "1. Deposit"
                );

                System.out.println(
                        "2. Transfer Money"
                );

                System.out.println(
                        "3. Withdraw"
                );

                System.out.println(
                        "4. Purchase Phone Credit"
                );

                System.out.println(
                        "5. Delete Account"
                );

                System.out.println(
                        "6. Logout"
                );

                System.out.print(
                        "Choose an option: "
                );

                int choice = readInt();

                switch (choice) {

                    case 1:
                        deposit(account);
                        break;

                    case 2:
                        transfer(account);
                        break;

                    case 3:
                        withdraw(account);
                        break;

                    case 4:
                        recharge(account);
                        break;

                    case 5:

                        if (deleteAccount(account)) {
                            loggedIn = false;
                        }

                        break;

                    case 6:

                        System.out.println(
                                "Logged out successfully."
                        );

                        loggedIn = false;
                        break;

                    default:

                        System.out.println(
                                "Invalid option."
                        );
                }

            } catch (SQLException e) {

                System.out.println(
                        "Database error: "
                                + e.getMessage()
                );
            }
        }
    }

    // =====================================================
    // DEPOSIT
    // =====================================================

    private static void deposit(
            BankAccount account)
            throws SQLException {

        System.out.println();
        System.out.println(
                "========== DEPOSIT =========="
        );

        System.out.print(
                "Enter amount (0 to return): "
        );

        BigDecimal amount = readAmount();

        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {

            System.out.println(
                    "Amount must be positive."
            );

            return;
        }

        bankingService.deposit(
                account,
                amount
        );

        /*
         * Update local object after successful
         * database transaction.
         */

        account.setBalance(
                account.getBalance().add(amount)
        );

        System.out.println(
                "Deposit successful."
        );

        System.out.println(
                "New balance: $"
                        + account.getBalance()
        );
    }

    // =====================================================
    // WITHDRAW
    // =====================================================

    private static void withdraw(
            BankAccount account)
            throws SQLException {

        System.out.println();
        System.out.println(
                "========== WITHDRAW =========="
        );

        System.out.print(
                "Enter amount (0 to return): "
        );

        BigDecimal amount = readAmount();

        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {

            System.out.println(
                    "Amount must be positive."
            );

            return;
        }

        boolean success =
                bankingService.withdraw(
                        account,
                        amount
                );

        if (!success) {

            System.out.println(
                    "Insufficient balance."
            );

            return;
        }

        account.setBalance(
                account.getBalance().subtract(amount)
        );

        System.out.println(
                "Withdrawal successful."
        );

        System.out.println(
                "New balance: $"
                        + account.getBalance()
        );
    }

    // =====================================================
    // TRANSFER
    // =====================================================

    private static void transfer(
            BankAccount sender)
            throws SQLException {

        System.out.println();
        System.out.println(
                "========== TRANSFER =========="
        );

        System.out.print(
                "Destination account number (0 to return): "
        );

        int destinationNumber = readInt();

        if (destinationNumber == 0) {
            return;
        }

        BankAccount receiver =
                bankingService.findAccount(
                        destinationNumber
                );

        if (receiver == null) {

            System.out.println(
                    "Destination account does not exist."
            );

            return;
        }

        if (receiver.getAccountId()
                == sender.getAccountId()) {

            System.out.println(
                    "You cannot transfer to your own account."
            );

            return;
        }

        System.out.println(
                "Receiver: "
                        + receiver.getOwnerName()
        );

        System.out.print(
                "Enter transfer amount (0 to return): "
        );

        BigDecimal amount = readAmount();

        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {

            System.out.println(
                    "Amount must be positive."
            );

            return;
        }

        /*
         * Refresh sender balance before transfer.
         */

        BankAccount freshSender =
                bankingService.findAccount(
                        sender.getAccountNumber()
                );

        if (freshSender == null) {

            System.out.println(
                    "Sender account no longer exists."
            );

            return;
        }

        sender.setBalance(
                freshSender.getBalance()
        );

        if (amount.compareTo(
                sender.getBalance()) > 0) {

            System.out.println(
                    "Insufficient balance."
            );

            return;
        }

        System.out.print(
                "Enter your password: "
        );

        String password =
                scanner.nextLine();

        BankAccount verified =
                bankingService.login(
                        sender.getAccountNumber(),
                        password
                );

        if (verified == null) {

            System.out.println(
                    "Incorrect password."
            );

            return;
        }

        boolean success =
                bankingService.transfer(
                        sender,
                        receiver,
                        amount
                );

        if (success) {

            /*
             * Update sender's local balance.
             */

            sender.setBalance(
                    sender.getBalance().subtract(amount)
            );

            System.out.println(
                    "Transfer completed successfully."
            );

            System.out.println(
                    "Transferred: $"
                            + amount
            );

            System.out.println(
                    "New balance: $"
                            + sender.getBalance()
            );

        } else {

            System.out.println(
                    "Transfer failed."
            );
        }
    }

    // =====================================================
    // RECHARGE
    // =====================================================

    private static void recharge(
            BankAccount account)
            throws SQLException {

        System.out.println();
        System.out.println(
                "========== PHONE RECHARGE =========="
        );

        System.out.println(
                "1. Irancell"
        );

        System.out.println(
                "2. Hamrah Aval"
        );

        System.out.println(
                "3. Rightel"
        );

        System.out.println(
                "0. Return"
        );

        System.out.print(
                "Choose operator: "
        );

        int operatorChoice = readInt();

        if (operatorChoice == 0) {
            return;
        }

        String operator;

        switch (operatorChoice) {

            case 1:
                operator = "Irancell";
                break;

            case 2:
                operator = "Hamrah Aval";
                break;

            case 3:
                operator = "Rightel";
                break;

            default:

                System.out.println(
                        "Invalid operator."
                );

                return;
        }

        System.out.println();

        System.out.println(
                "1. $20"
        );

        System.out.println(
                "2. $50"
        );

        System.out.println(
                "3. $100"
        );

        System.out.println(
                "4. $200"
        );

        System.out.println(
                "0. Return"
        );

        System.out.print(
                "Choose recharge amount: "
        );

        int amountChoice = readInt();

        BigDecimal amount;

        switch (amountChoice) {

            case 1:
                amount = new BigDecimal("20");
                break;

            case 2:
                amount = new BigDecimal("50");
                break;

            case 3:
                amount = new BigDecimal("100");
                break;

            case 4:
                amount = new BigDecimal("200");
                break;

            case 0:
                return;

            default:

                System.out.println(
                        "Invalid amount."
                );

                return;
        }





        if (account.getBalance()
                .compareTo(amount) < 0) {

            System.out.println(
                    "Insufficient balance."
            );

            return;
        }

        String rechargeCode =
                bankingService.purchaseRecharge(
                        account,
                        operator,
                        amount
                );

        if (rechargeCode == null) {

            System.out.println(
                    "Recharge purchase failed."
            );

            return;
        }

        account.setBalance(
                account.getBalance()
                        .subtract(amount)
        );

        System.out.println();
        System.out.println(
                "Recharge purchased successfully!"
        );

        System.out.println(
                "Operator: "
                        + operator
        );

        System.out.println(
                "Amount: $"
                        + amount
        );

        System.out.println(
                "Recharge code: "
                        + rechargeCode
        );

        System.out.println(
                "Remaining balance: $"
                        + account.getBalance()
        );
    }

    // =====================================================
    // DELETE ACCOUNT
    // =====================================================

    private static boolean deleteAccount(
            BankAccount account)
            throws SQLException {

        System.out.println();
        System.out.println(
                "========== DELETE ACCOUNT =========="
        );

        System.out.print(
                "Enter your password: "
        );

        String password =
                scanner.nextLine();

        BankAccount verified =
                bankingService.login(
                        account.getAccountNumber(),
                        password
                );

        if (verified == null) {

            System.out.println(
                    "Incorrect password."
            );

            return false;
        }

        bankingService.deleteAccount(
                account
        );

        System.out.println(
                "Account deleted successfully."
        );

        return true;
    }

    // =====================================================
    // READ INT
    // =====================================================

    private static int readInt() {

        while (true) {

            String input =
                    scanner.nextLine().trim();

            try {

                return Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.print(
                        "Enter a valid number: "
                );
            }
        }
    }

    // =====================================================
    // READ AMOUNT
    // =====================================================

    private static BigDecimal readAmount() {

        while (true) {

            String input =
                    scanner.nextLine().trim();

            try {

                return new BigDecimal(input);

            } catch (NumberFormatException e) {

                System.out.print(
                        "Enter a valid amount: "
                );
            }
        }
    }

    // =====================================================
    // PAUSE
    // =====================================================

    private static void pause() {

        System.out.println();
        System.out.println(
                "Press Enter to continue..."
        );

        scanner.nextLine();
    }
}