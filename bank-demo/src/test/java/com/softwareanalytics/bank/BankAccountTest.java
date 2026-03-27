package com.softwareanalytics.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for BankAccount (~70% coverage).
 * Intentionally leaves some paths uncovered for Software Analytics course exercise.
 */
@DisplayName("BankAccount Tests")
class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("Alice", 100.0);
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("valid arguments: asserts owner, balance, and isFrozen=false")
        void constructorWithValidArguments() {
            BankAccount acc = new BankAccount("Bob", 250.50);

            assertEquals("Bob", acc.getOwner());
            assertEquals(250.50, acc.getBalance());
            assertFalse(acc.isFrozen());
        }

        @Test
        @DisplayName("valid arguments: calls freeze() and asserts isFrozen=true")
        void constructorFrozen() {
            BankAccount acc = new BankAccount("Bob", 250.50);

            acc.freeze();
            assertTrue(acc.isFrozen());
        }

        @Test
        @DisplayName("valid arguments: calls freeze() and unfreeze() and asserts isFrozen=false")
        void constructorUnfrozen() {
            BankAccount acc = new BankAccount("Bob", 250.50);

            acc.freeze();
            acc.unfreeze();
            assertFalse(acc.isFrozen());
        }

        @Test
        @DisplayName("fail path: null owner")
        void constructorNullOwner() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount(null, 100.0)
            );
            assertEquals("owner cannot be null", ex.getMessage());
        }

        @Test
        @DisplayName("fail path: blank owner")
        void constructorBlankOwner() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount("", 100.0)
            );
            assertEquals("owner cannot be blank", ex.getMessage());
        }

        @Test
        @DisplayName("fail path: negative starting balance")
        void constructorNegativeBalance() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount("Bobby", -10.0)
            );
            assertEquals("initial balance cannot be negative", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("deposit")
    class DepositTests {

        @Test
        @DisplayName("happy path: exact balance after deposit")
        void depositHappyPath() {
            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
        }

        @Test
        @DisplayName("multiple times: exact cumulative balance")
        void depositMultipleTimes() {
            account.deposit(25.0);
            account.deposit(75.0);
            account.deposit(10.0);

            assertEquals(210.0, account.getBalance());
        }

        @Test
        @DisplayName("fail path: frozen account")
        void depositFrozen() {
            account.freeze();

            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> account.deposit(50.0)
            );
            assertEquals("account is frozen", ex.getMessage());
        }

        @Test
        @DisplayName("fail path: negative amount")
        void depositNegative() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.deposit(-10.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("withdraw")
    class WithdrawTests {

        @Test
        @DisplayName("happy path: exact balance after withdrawal")
        void withdrawHappyPath() {
            account.withdraw(30.0);

            assertEquals(70.0, account.getBalance());
        }

        @Test
        @DisplayName("exact balance to zero")
        void withdrawExactBalanceToZero() {
            account.withdraw(100.0);

            assertEquals(0.0, account.getBalance());
        }

        @Test
        @DisplayName("insufficient funds: throws IllegalArgumentException")
        void withdrawInsufficientFunds() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(150.0)
            );
            assertEquals("insufficient funds", ex.getMessage());
        }

        @Test
        @DisplayName("negative amount: throws IllegalArgumentException")
        void withdrawNegativeAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(-10.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

        @Test
        @DisplayName("fail path: account is frozen")
        void withdrawFrozen() {
            account.freeze();
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> account.withdraw(50.0)
            );
            assertEquals("account is frozen", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("transfer")
    class TransferTests {

        @Test
        @DisplayName("happy path: exact balances after transfer")
        void transferHappyPath() {
            BankAccount acc = new BankAccount("Bob", 100.0);
            account.transfer(acc, 30.0);

            assertEquals(70.0, account.getBalance());
            assertEquals(130.0, acc.getBalance());
        }

        @Test
        @DisplayName("fail path: no target for transfer")
        void transferToNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(null, 30.0)
            );
            assertEquals("target cannot be null", ex.getMessage());
        }

        @Test
        @DisplayName("fail path: transferring to self")
        void transferToSelf() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(account, 30.0)
            );
            assertEquals("cannot transfer to self", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("interest")
    class InterestTests {
        @Test
        @DisplayName("happy path: correct balance after interest")
        void interestHappyPath() {
            account.applyMonthlyInterest(12.0);

            assertEquals(101.0, account.getBalance());
        }

        @Test
        @DisplayName("neutral path: zero balance")
        void interestZeroBalance() {
            BankAccount acc = new BankAccount("Bob", 0.0);
            acc.applyMonthlyInterest(12.0);

            assertEquals(0.0, acc.getBalance());
        }

        @Test
        @DisplayName("fail path: negative rate")
        void interestNegativeRate() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.applyMonthlyInterest(-10.0)
            );
            assertEquals("rate cannot be negative", ex.getMessage());
        }
    }
}
