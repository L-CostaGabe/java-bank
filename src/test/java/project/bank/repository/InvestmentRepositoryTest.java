package project.bank.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project.bank.exception.NoFundsNotFoundException;
import project.bank.exception.WalletNotFoundException;
import project.bank.model.AccountWallet;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvestmentRepositoryTest {

    private InvestmentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InvestmentRepository();
    }

    @Test
    void shouldDepositFundsFromAccountToInvestmentWalletWhenBalanceIsSufficient() {
        var account = new AccountWallet(500L, List.of("user@example.com"));
        var investment = repository.create(10L, 100L);
        var wallet = repository.initInvestment(account, investment.id());

        var updatedWallet = repository.deposit("user@example.com", 150L);

        assertSame(wallet, updatedWallet);
        assertEquals(250L, account.getFunds());
        assertEquals(250L, updatedWallet.getFunds());
    }

    @Test
    void shouldThrowNoFundsNotFoundExceptionAndPreserveBalancesWhenAccountHasInsufficientFunds() {
        var account = new AccountWallet(500L, List.of("user@example.com"));
        var investment = repository.create(10L, 100L);
        var wallet = repository.initInvestment(account, investment.id());

        assertThrows(NoFundsNotFoundException.class,
                () -> repository.deposit("user@example.com", 401L));

        assertEquals(400L, account.getFunds());
        assertEquals(100L, wallet.getFunds());
    }

    @Test
    void shouldThrowWalletNotFoundExceptionWhenInvestmentWalletDoesNotExist() {
        assertThrows(WalletNotFoundException.class,
                () -> repository.deposit("missing@example.com", 100L));
    }
}
