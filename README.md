# 🏦 Banking System

A console-based banking management system developed using **Java, JDBC, and Microsoft SQL Server**.

This project was developed as a university project and later enhanced with database integration, secure password hashing, transaction management, and a layered software architecture.

---

## 📌 Overview

Banking System allows users to create and manage bank accounts through a console-based application.

Users can:

- Create a bank account
- Login using account number and password
- Deposit money
- Withdraw money
- Transfer money between accounts
- Purchase mobile phone recharge
- View current account balance
- Delete their bank account
- Logout from the system

All account and transaction data are stored in **Microsoft SQL Server**.

---

## 🚀 Features

### 👤 Account Management

- Create a new bank account
- Automatically generate a unique account number
- Initial balance of `$10,000`
- Full name validation
- Password validation
- Secure password hashing using SHA-256
- Login authentication
- Delete account

### 💰 Banking Operations

#### Deposit

Users can add money to their account.

The deposit operation:

1. Updates the account balance
2. Creates a transaction record
3. Uses database transaction management

#### Withdraw

Users can withdraw money from their account.

The system checks:

- Amount must be positive
- Account must have sufficient balance

The withdrawal is rejected if the balance is insufficient.

#### Money Transfer

Users can transfer money to another bank account.

The transfer operation is implemented using a database transaction:

1. Withdraw money from sender
2. Deposit money into receiver
3. Create sender transaction
4. Create receiver transaction
5. Commit the transaction

If any step fails, the entire operation is rolled back using `ROLLBACK`.

This prevents situations where money is deducted from one account but not added to the other account.

---

## 📱 Mobile Recharge

Users can purchase mobile phone recharge from different operators.

Supported operators:

- Irancell
- Hamrah Aval
- Rightel

Available recharge amounts:

- `$20`
- `$50`
- `$100`
- `$200`

After a successful purchase:

- The recharge amount is deducted from the account
- A random 20-digit recharge code is generated
- The recharge transaction is stored in SQL Server

---

## 🔐 Security

The system does not store plain-text passwords.

Passwords are converted into SHA-256 hashes before being stored in the database.

Example:


User Password
      ↓
   SHA-256
      ↓
Password Hash
      ↓
SQL Server

Login authentication compares the SHA-256 hash of the entered password with the stored hash.

🏗️ Architecture

The project follows a layered architecture.

                ┌──────────────┐
                │    Main      │
                │  Console UI  │
                └──────┬───────┘
                       │
                       ▼
              ┌─────────────────┐
              │ BankingService   │
              │ Business Logic   │
              └────────┬────────┘
                       │
                       ▼
              ┌─────────────────┐
              │ BankAccountDAO  │
              │ Database Access │
              └────────┬────────┘
                       │
                       ▼
              ┌─────────────────┐
              │   SQL Server    │
              │ BankingSystemDB │
              └─────────────────┘
Project Layers
Model

Contains the application's data models.

model/
└── BankAccount.java
DAO

Responsible for database operations.

dao/
└── BankAccountDAO.java
Service

Contains business logic and coordinates DAO operations.

service/
└── BankingService.java
Utility

Contains shared utilities such as database connection and input validation.

util/
├── DatabaseConnection.java
└── InputValidator.java
🗄️ Database

The project uses:

Microsoft SQL Server

Database name:

BankingSystemDB
Database Tables
BankingSystemDB
│
├── BankAccounts
│
├── BankTransactions
│
└── RechargeTransactions
BankAccounts

Stores bank account information.

Main fields:

AccountID
AccountNumber
OwnerName
PasswordHash
Balance
CreatedAt
BankTransactions

Stores banking transactions.

Supported transaction types include:

DEPOSIT
WITHDRAW
TRANSFER_OUT
TRANSFER_IN

The table also stores the related account for money transfers.

RechargeTransactions

Stores mobile recharge purchases.

It contains:

AccountID
OperatorName
Amount
RechargeCode
CreatedAt
🔄 Transaction Management

Money transfers use JDBC transaction management.

Example:

connection.setAutoCommit(false);


try {


    // Withdraw from sender


    // Deposit to receiver


    // Insert sender transaction


    // Insert receiver transaction


    connection.commit();


} catch (SQLException e) {


    connection.rollback();


    throw e;


}
Why Transactions?

Without transaction management, this could happen:

Sender balance
     ↓
- $100
     ↓
ERROR
     ↓
Receiver does not receive $100

With transaction management:

        START TRANSACTION
               │
               ▼
      Withdraw from sender
               │
               ▼
      Deposit to receiver
               │
               ▼
       Record transactions
               │
               ▼
             COMMIT

If an error occurs:

        START TRANSACTION
               │
               ▼
             ERROR
               │
               ▼
           ROLLBACK
               │
               ▼
    Database returns to
      previous state
🛠️ Technologies
Technology	Usage
Java 17	Application development
JDBC	Database connectivity
Microsoft SQL Server	Database
Maven	Dependency management
IntelliJ IDEA	Development environment
SHA-256	Password hashing
📁 Project Structure
BankingSystem/
│
├── src/
│   └── main/
│       └── java/
│           │
│           ├── Main.java
│           │
│           ├── model/
│           │   └── BankAccount.java
│           │
│           ├── dao/
│           │   └── BankAccountDAO.java
│           │
│           ├── service/
│           │   └── BankingService.java
│           │
│           └── util/
│               ├── DatabaseConnection.java
│               └── InputValidator.java
│
├── database/
│   └── BankingSystemDB.sql
│
├── README.md
├── .gitignore
└── pom.xml
⚙️ Installation & Setup
1. Clone the repository
git clone https://github.com/sophiedlk/BankingSystem-Java-SQLServer.git
3. Create the database

Open Microsoft SQL Server Management Studio.

Run:

database/BankingSystemDB.sql

This will create:

BankingSystemDB

and all required tables.

3. Configure SQL Server

The application uses the following JDBC connection:

jdbc:sqlserver://localhost:1433;
databaseName=BankingSystemDB;
integratedSecurity=true;
encrypt=false;
trustServerCertificate=true;

Make sure SQL Server is running locally.

4. Configure JDBC Driver

The project uses the Microsoft SQL Server JDBC driver through Maven.

5. Run the application

Run:

Main.java
🧪 Testing

The following operations have been tested:

 Account creation
 Account number generation
 Password validation
 Login
 Invalid login handling
 Deposit
 Withdraw
 Insufficient balance handling
 Money transfer
 Transaction rollback
 Mobile recharge
 Recharge transaction storage
 Account deletion
 SQL Server persistence
🔮 Future Improvements

Possible future improvements include:

Graphical User Interface using JavaFX or Swing
BCrypt or Argon2 password hashing
Transaction history interface
Admin dashboard
Account statements
Multiple user roles
REST API using Spring Boot
Unit and integration testing
Logging system
Docker support
Automated database migrations
👩‍💻 Author

Sophia Delkash

Computer Engineering Student

📄 License

This project was developed for educational and portfolio purposes.
