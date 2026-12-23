package com.transferflowapi.transfer.domain.valueobject;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;

import java.util.Objects;
import java.util.regex.Pattern;

public final class AccountNumber {

    private static final Pattern ACCOUNT_NUMBER_PATTERN =
            Pattern.compile("[0-9]{10}");

    private final String number;

    public AccountNumber(String number) {

        if (number == null
                || !ACCOUNT_NUMBER_PATTERN.matcher(number).matches()) {

            throw new InvalidTransferException(
                    "O número da conta deve possuir exatamente dez dígitos."
            );
        }

        this.number = number;
    }

    public String getNumber() {
        return number;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof AccountNumber)) {
            return false;
        }

        AccountNumber that = (AccountNumber) object;

        return Objects.equals(number, that.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }
}
