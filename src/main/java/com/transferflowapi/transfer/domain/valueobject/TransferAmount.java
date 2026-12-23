package com.transferflowapi.transfer.domain.valueobject;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class TransferAmount {

    private static final int MONETARY_SCALE = 2;

    private static final BigDecimal MAX_TRANSFER_AMOUNT =
            new BigDecimal("99999999999999999.99");

    private final BigDecimal amount;

    public TransferAmount(BigDecimal amount) {

        if (amount == null) {
            throw new InvalidTransferException(
                    "O valor da transferência é obrigatório."
            );
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferException(
                    "O valor da transferência deve ser maior que zero."
            );
        }

        if (amount.scale() > MONETARY_SCALE) {
            throw new InvalidTransferException(
                    "O valor da transferência deve possuir "
                            + "no máximo duas casas decimais."
            );
        }

        if (amount.compareTo(MAX_TRANSFER_AMOUNT) > 0) {
            throw new InvalidTransferException(
                    "O valor da transferência excede o limite permitido."
            );
        }

        this.amount = amount.setScale(
                MONETARY_SCALE,
                RoundingMode.UNNECESSARY
        );
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof TransferAmount)) {
            return false;
        }

        TransferAmount that = (TransferAmount) object;

        return Objects.equals(amount, that.amount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount);
    }
}
