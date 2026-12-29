package com.transferflowapi.transfer.domain.valueobject;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Valor monetário da transferência")
class TransferAmountTest {

    @ParameterizedTest
    @CsvSource({
            "1, 1.00",
            "10.5, 10.50",
            "1000.99, 1000.99",
            "0.01, 0.01",
            "99999999999999999.99, 99999999999999999.99"
    })
    @DisplayName("Deve normalizar valores monetários")
    void shouldNormalizeTransferAmount(
            String input,
            String expected
    ) {

        TransferAmount transferAmount =
                new TransferAmount(new BigDecimal(input));

        assertEquals(
                new BigDecimal(expected),
                transferAmount.getAmount()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "-1",
            "-100.50",
            "1.001",
            "0.001",
            "100000000000000000.00"
    })
    @DisplayName("Deve rejeitar valores inválidos")
    void shouldRejectInvalidTransferAmount(String input) {

        assertThrows(
                InvalidTransferException.class,
                () -> new TransferAmount(
                        new BigDecimal(input)
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar valor nulo")
    void shouldRejectNullTransferAmount() {

        assertThrows(
                InvalidTransferException.class,
                () -> new TransferAmount(null)
        );
    }

    @Test
    @DisplayName("Deve comparar valores monetários normalizados")
    void shouldCompareNormalizedAmounts() {

        TransferAmount first =
                new TransferAmount(new BigDecimal("100"));

        TransferAmount second =
                new TransferAmount(new BigDecimal("100.00"));

        TransferAmount third =
                new TransferAmount(new BigDecimal("200.00"));

        Predicate<Object> equality = first::equals;

        assertAll(
                () -> assertTrue(equality.test(first)),
                () -> assertTrue(equality.test(second)),
                () -> assertEquals(second, first),
                () -> assertEquals(
                        first.hashCode(),
                        second.hashCode()
                ),
                () -> assertFalse(equality.test(third)),
                () -> assertFalse(equality.test(null)),
                () -> assertFalse(equality.test("100.00"))
        );
    }
}
