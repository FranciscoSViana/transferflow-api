package com.transferflowapi.transfer.domain.valueobject;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Número da conta bancária")
class AccountNumberTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "1234567890",
            "0001234567",
            "0000000000"
    })
    @DisplayName("Deve aceitar contas com dez dígitos")
    void shouldAcceptValidAccountNumber(String number) {

        AccountNumber accountNumber =
                new AccountNumber(number);

        assertEquals(number, accountNumber.getNumber());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "123456789",
            "12345678901",
            "123456789A",
            "12345-6789",
            "12345 6789",
            " 1234567890"
    })
    @DisplayName("Deve rejeitar contas inválidas")
    void shouldRejectInvalidAccountNumber(String number) {

        assertThrows(
                InvalidTransferException.class,
                () -> new AccountNumber(number)
        );
    }

    @Test
    @DisplayName("Deve comparar contas pelo número")
    void shouldCompareAccountsByNumber() {

        AccountNumber first =
                new AccountNumber("1234567890");

        AccountNumber second =
                new AccountNumber("1234567890");

        AccountNumber third =
                new AccountNumber("0987654321");

        assertAll(
                () -> assertEquals(first, first),
                () -> assertEquals(first, second),
                () -> assertEquals(
                        first.hashCode(),
                        second.hashCode()
                ),
                () -> assertNotEquals(first, third),
                () -> assertNotEquals(first, null),
                () -> assertNotEquals(first, "1234567890")
        );
    }
}
