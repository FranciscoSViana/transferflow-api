package com.transferflowapi.transfer.domain.rule;

import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;

public enum TransferFeeRule {

    SAME_DAY(
            0,
            0,
            "3.00",
            "0.025"
    ),

    ONE_TO_TEN_DAYS(
            1,
            10,
            "12.00",
            "0.000"
    ),

    ELEVEN_TO_TWENTY_DAYS(
            11,
            20,
            "0.00",
            "0.082"
    ),

    TWENTY_ONE_TO_THIRTY_DAYS(
            21,
            30,
            "0.00",
            "0.069"
    ),

    THIRTY_ONE_TO_FORTY_DAYS(
            31,
            40,
            "0.00",
            "0.047"
    ),

    FORTY_ONE_TO_FIFTY_DAYS(
            41,
            50,
            "0.00",
            "0.017"
    );

    private static final int MONETARY_SCALE = 2;

    private final int minimumDays;
    private final int maximumDays;
    private final BigDecimal fixedFee;
    private final BigDecimal percentageRate;

    TransferFeeRule(
            int minimumDays,
            int maximumDays,
            String fixedFee,
            String percentageRate
    ) {
        this.minimumDays = minimumDays;
        this.maximumDays = maximumDays;
        this.fixedFee = new BigDecimal(fixedFee);
        this.percentageRate = new BigDecimal(percentageRate);
    }

    public boolean isApplicable(long daysInAdvance) {

        return daysInAdvance >= minimumDays
                && daysInAdvance <= maximumDays;
    }

    public BigDecimal calculateFee(TransferAmount transferAmount) {

        if (transferAmount == null) {
            throw new InvalidTransferException(
                    "O valor da transferência é obrigatório."
            );
        }

        return transferAmount.getAmount()
                .multiply(percentageRate)
                .add(fixedFee)
                .setScale(
                        MONETARY_SCALE,
                        RoundingMode.HALF_UP
                );
    }

    public static TransferFeeRule findApplicableRule(
            long daysInAdvance
    ) {

        return Arrays.stream(values())
                .filter(rule -> rule.isApplicable(daysInAdvance))
                .findFirst()
                .orElseThrow(
                        () -> new FeeNotApplicableException(
                                daysInAdvance
                        )
                );
    }

    public int getMinimumDays() {
        return minimumDays;
    }

    public int getMaximumDays() {
        return maximumDays;
    }

    public BigDecimal getFixedFee() {
        return fixedFee;
    }

    public BigDecimal getPercentageRate() {
        return percentageRate;
    }
}
