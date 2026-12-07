package project.bank.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project.bank.exception.AccountNotFoundException;
import project.bank.exception.PixInUseException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountRepositoryTest {

    private AccountRepository repository;

    @BeforeEach
    void setUp() {
        repository = new AccountRepository();
    }

    @Test
    void shouldCreateAccountWithNewPix() {
        var pix = List.of("user@example.com");
        var account = repository.create(pix, 100L);

        assertNotNull(account);
        assertEquals(pix, account.getPix());
        assertEquals(100L, account.getFunds());
        assertEquals(1, repository.list().size());
        assertEquals(account, repository.findByPix("user@example.com"));
    }

    @Test
    void shouldThrowPixInUseExceptionWhenCreatingSecondAccountWithSamePix() {
        repository.create(List.of("pix@example.com"), 100L);

        assertThrows(PixInUseException.class,
                () -> repository.create(List.of("pix@example.com"), 200L));
    }

    @Test
    void shouldThrowAccountNotFoundExceptionWhenFindByNonExistentPix() {
        assertThrows(AccountNotFoundException.class,
                () -> repository.findByPix("missing@example.com"));
    }

    @Test
    void shouldCreateSecondAccountWithDifferentPix() {
        repository.create(List.of("first@example.com"), 100L);
        repository.create(List.of("second@example.com"), 200L);

        assertEquals(2, repository.list().size());
    }

    @Test
    void shouldThrowPixInUseExceptionWhenOnlyOneOfSeveralPixIsRepeated() {
        repository.create(List.of("a@x.com", "b@x.com"), 100L);

        assertThrows(PixInUseException.class,
                () -> repository.create(List.of("c@x.com", "b@x.com"), 200L));
    }

    @Test
    void shouldCreateAccountWithZeroInitialFunds() {
        var account = repository.create(List.of("zero@example.com"), 0L);

        assertNotNull(account);
        assertEquals(0L, account.getFunds());
        assertEquals(1, repository.list().size());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenCreatingAccountWithNegativeInitialFunds() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.create(List.of("neg@example.com"), -1L));

        assertEquals(0, repository.list().size());
    }

    @Test
    void shouldRejectDepositWithZeroOrNegativeAmountAndPreserveBalance() {
        var account = repository.create(List.of("dep@example.com"), 100L);

        assertThrows(IllegalArgumentException.class,
                () -> repository.deposit("dep@example.com", 0L));
        assertThrows(IllegalArgumentException.class,
                () -> repository.deposit("dep@example.com", -50L));

        assertEquals(100L, account.getFunds());
    }

    @Test
    void shouldRejectWithdrawWithZeroOrNegativeAmountAndPreserveBalance() {
        var account = repository.create(List.of("wd@example.com"), 100L);

        assertThrows(IllegalArgumentException.class,
                () -> repository.withdraw("wd@example.com", 0L));
        assertThrows(IllegalArgumentException.class,
                () -> repository.withdraw("wd@example.com", -50L));

        assertEquals(100L, account.getFunds());
    }

    @Test
    void shouldRejectTransferWithZeroOrNegativeAmountAndPreserveBalances() {
        var source = repository.create(List.of("src@example.com"), 200L);
        var target = repository.create(List.of("dst@example.com"), 50L);

        assertThrows(IllegalArgumentException.class,
                () -> repository.transferMoney("src@example.com", "dst@example.com", 0L));
        assertThrows(IllegalArgumentException.class,
                () -> repository.transferMoney("src@example.com", "dst@example.com", -25L));

        assertEquals(200L, source.getFunds());
        assertEquals(50L, target.getFunds());
    }
}
