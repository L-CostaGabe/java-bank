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
}
