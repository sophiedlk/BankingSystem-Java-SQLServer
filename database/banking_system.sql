CREATE DATABASE BankingSystemDB;
GO

USE BankingSystemDB;
GO

-- =============================================
-- BANK ACCOUNTS
-- =============================================

CREATE TABLE BankAccounts
(
    AccountID INT IDENTITY(1,1) PRIMARY KEY,

    AccountNumber INT NOT NULL UNIQUE,

    OwnerName NVARCHAR(100) NOT NULL,

    PasswordHash VARCHAR(64) NOT NULL,

    Balance DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_BankAccounts_Balance DEFAULT 10000.00,

    CreatedAt DATETIME2 NOT NULL
        CONSTRAINT DF_BankAccounts_CreatedAt
        DEFAULT SYSDATETIME(),

    CONSTRAINT CK_BankAccounts_Balance
        CHECK (Balance >= 0)
);
GO


-- =============================================
-- TRANSACTIONS
-- =============================================

CREATE TABLE BankTransactions
(
    TransactionID BIGINT IDENTITY(1,1) PRIMARY KEY,

    AccountID INT NOT NULL,

    TransactionType VARCHAR(30) NOT NULL,

    Amount DECIMAL(18,2) NOT NULL,

    RelatedAccountID INT NULL,

    Description NVARCHAR(500) NULL,

    CreatedAt DATETIME2 NOT NULL
        CONSTRAINT DF_BankTransactions_CreatedAt
        DEFAULT SYSDATETIME(),

    CONSTRAINT FK_BankTransactions_Account
        FOREIGN KEY (AccountID)
            REFERENCES BankAccounts(AccountID),

    CONSTRAINT FK_BankTransactions_RelatedAccount
        FOREIGN KEY (RelatedAccountID)
            REFERENCES BankAccounts(AccountID),

    CONSTRAINT CK_BankTransactions_Amount
        CHECK (Amount > 0)
);
GO


-- =============================================
-- RECHARGES
-- =============================================

CREATE TABLE RechargeTransactions
(
    RechargeID BIGINT IDENTITY(1,1) PRIMARY KEY,

    AccountID INT NOT NULL,

    OperatorName VARCHAR(30) NOT NULL,

    Amount DECIMAL(18,2) NOT NULL,

    RechargeCode VARCHAR(20) NOT NULL UNIQUE,

    CreatedAt DATETIME2 NOT NULL
        CONSTRAINT DF_RechargeTransactions_CreatedAt
        DEFAULT SYSDATETIME(),

    CONSTRAINT FK_RechargeTransactions_Account
        FOREIGN KEY (AccountID)
            REFERENCES BankAccounts(AccountID),

    CONSTRAINT CK_RechargeTransactions_Amount
        CHECK (Amount > 0)
);
GO


-- =============================================
-- INDEXES
-- =============================================

CREATE INDEX IX_BankAccounts_AccountNumber
    ON BankAccounts(AccountNumber);

CREATE INDEX IX_BankTransactions_AccountID
    ON BankTransactions(AccountID);

CREATE INDEX IX_RechargeTransactions_AccountID
    ON RechargeTransactions(AccountID);
GO