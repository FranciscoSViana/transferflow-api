package com.transferflowapi.transfer.domain.rule;

import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Regras de taxas financeiras")
class TransferFeeRuleTest {

    @ParameterizedTest
    @CsvSource({
            "SAME_DAY, 0, 0, 3.00, 0.025",
            "ONE_TO_TEN_DAYS, 1, 10, 12.00, 0.000",
            "ELEVEN_TO_TWENTY_DAYS, 11, 20, 0.00, 0.082",
            "TWENTY_ONE_TO_THIRTY_DAYS, 21, 30, 0.00, 0.069",
            "THIRTY_ONE_TO_FORTY_DAYS, 31, 40, 0.00, 0.047",
            "FORTY_ONE_TO_FIFTY_DAYS, 41, 50, 0.00, 0.017"
    })
    @DisplayName("Deve possuir os parâmetros financeiros esperados")
    void shouldHaveExpectedRuleParameters(
            TransferFeeRule rule,
            int minimumDays,
            int maximumDays,
            String fixedFee,
            String percentageRate
    ) {

        assertAll(
                () -> assertEquals(
                        minimumDays,
                        rule.getMinimumDays()
                ),
                () -> assertEquals(
                        maximumDays,
                        rule.getMaximumDays()
                ),
                () -> assertEquals(
                        new BigDecimal(fixedFee),
                        rule.getFixedFee()
                ),
                () -> assertEquals(
                        new BigDecimal(percentageRate),
                        rule.getPercentageRate()
                )
        );
    }

    @ParameterizedTest
    @EnumSource(TransferFeeRule.class)
    @DisplayName("Deve respeitar os limites de cada faixa")
    void shouldRespectRuleBoundaries(TransferFeeRule rule) {

        assertAll(
                () -> assertTrue(
                        rule.isApplicable(rule.getMinimumDays())
                ),
                () -> assertTrue(
                        rule.isApplicable(rule.getMaximumDays())
                ),
                () -> assertFalse(
                        rule.isApplicable(
                                (long) rule.getMinimumDays() - 1
                        )
                ),
                () -> assertFalse(
                        rule.isApplicable(
                                (long) rule.getMaximumDays() + 1
                        )
                )
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 51, 365})
    @DisplayName("Deve rejeitar prazos sem regra aplicável")
    void shouldRejectUnsupportedDays(long daysInAdvance) {

        FeeNotApplicableException exception = assertThrows(
                FeeNotApplicableException.class,
                () -> TransferFeeRule.findApplicableRule(
                        daysInAdvance
                )
        );

        assertEquals(
                daysInAdvance,
                exception.getDaysInAdvance()
        );
    }

    @Test
    @DisplayName("Deve possuir exatamente seis regras financeiras")
    void shouldHaveExactlySixRules() {

        assertEquals(
                6,
                TransferFeeRule.values().length
        );
    }

    @Test
    @DisplayName("Deve possuir uma única regra para cada prazo válido")
    void shouldHaveExactlyOneRuleForEachValidDay() {

        for (long day = 0; day <= 50; day++) {

            final long daysInAdvance = day;

            long applicableRules = Arrays.stream(
                            TransferFeeRule.values()
                    )
                    .filter(
                            rule -> rule.isApplicable(daysInAdvance)
                    )
                    .count();

            assertEquals(
                    1L,
                    applicableRules,
                    "Quantidade incorreta de regras para "
                            + daysInAdvance
                            + " dias."
            );
        }
    }

    @Test
    @DisplayName("Deve rejeitar valor nulo no cálculo da regra")
    void shouldRejectNullAmountWhenCalculatingFee() {

        assertThrows(
                InvalidTransferException.class,
                () -> TransferFeeRule.SAME_DAY.calculateFee(null)
        );
    }

    @Test
    @DisplayName("Deve calcular taxa fixa e percentual")
    void shouldCalculateFixedAndPercentageFee() {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("1000.00")
                );

        BigDecimal fee = TransferFeeRule.SAME_DAY
                .calculateFee(transferAmount);

        assertEquals(
                new BigDecimal("28.00"),
                fee
        );
    }
}
