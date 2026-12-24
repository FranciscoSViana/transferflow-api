package com.transferflowapi.transfer.domain.model;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class TransferSchedule {

    private final UUID id;
    private final AccountNumber sourceAccount;
    private final AccountNumber destinationAccount;
    private final TransferAmount transferAmount;
    private final BigDecimal feeAmount;
    private final LocalDate transferDate;
    private final LocalDate scheduleDate;

    private TransferSchedule(
            UUID id,
            AccountNumber sourceAccount,
            AccountNumber destinationAccount,
            TransferAmount transferAmount,
            BigDecimal feeAmount,
            LocalDate transferDate,
            LocalDate scheduleDate
    ) {
        this.id = id;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.transferAmount = transferAmount;
        this.feeAmount = feeAmount;
        this.transferDate = transferDate;
        this.scheduleDate = scheduleDate;
    }

    public static TransferSchedule create(
            AccountNumber sourceAccount,
            AccountNumber destinationAccount,
            TransferAmount transferAmount,
            LocalDate transferDate,
            Clock clock,
            TransferFeeCalculator feeCalculator
    ) {

        validateAccounts(
                sourceAccount,
                destinationAccount
        );

        if (clock == null) {
            throw new IllegalArgumentException(
                    "O relógio da aplicação é obrigatório."
            );
        }

        if (feeCalculator == null) {
            throw new IllegalArgumentException(
                    "A calculadora de taxas é obrigatória."
            );
        }

        LocalDate scheduleDate = LocalDate.now(clock);

        BigDecimal feeAmount = feeCalculator.calculate(
                transferAmount,
                scheduleDate,
                transferDate
        );

        return new TransferSchedule(
                UUID.randomUUID(),
                sourceAccount,
                destinationAccount,
                transferAmount,
                feeAmount,
                transferDate,
                scheduleDate
        );
    }

    public static TransferSchedule restore(
            UUID id,
            AccountNumber sourceAccount,
            AccountNumber destinationAccount,
            TransferAmount transferAmount,
            BigDecimal feeAmount,
            LocalDate transferDate,
            LocalDate scheduleDate
    ) {

        Objects.requireNonNull(
                id,
                "O identificador do agendamento é obrigatório."
        );

        validateAccounts(
                sourceAccount,
                destinationAccount
        );

        Objects.requireNonNull(
                transferAmount,
                "O valor da transferência é obrigatório."
        );

        Objects.requireNonNull(
                feeAmount,
                "O valor histórico da taxa é obrigatório."
        );

        Objects.requireNonNull(
                transferDate,
                "A data da transferência é obrigatória."
        );

        Objects.requireNonNull(
                scheduleDate,
                "A data de agendamento é obrigatória."
        );

        if (feeAmount.signum() < 0) {
            throw new InvalidTransferException(
                    "O valor histórico da taxa não pode ser negativo."
            );
        }

        if (feeAmount.scale() > 2) {
            throw new InvalidTransferException(
                    "A taxa deve possuir no máximo duas casas decimais."
            );
        }

        if (feeAmount.compareTo(
                new BigDecimal("99999999999999999.99")
        ) > 0) {
            throw new InvalidTransferException(
                    "O valor histórico da taxa excede o limite permitido."
            );
        }

        if (transferDate.isBefore(scheduleDate)) {
            throw new InvalidTransferException(
                    "A data da transferência não pode ser anterior ao agendamento."
            );
        }

        return new TransferSchedule(
                id,
                sourceAccount,
                destinationAccount,
                transferAmount,
                feeAmount.setScale(
                        2,
                        RoundingMode.UNNECESSARY
                ),
                transferDate,
                scheduleDate
        );
    }

    private static void validateAccounts(
            AccountNumber sourceAccount,
            AccountNumber destinationAccount
    ) {

        if (sourceAccount == null) {
            throw new InvalidTransferException(
                    "A conta de origem é obrigatória."
            );
        }

        if (destinationAccount == null) {
            throw new InvalidTransferException(
                    "A conta de destino é obrigatória."
            );
        }

        if (sourceAccount.equals(destinationAccount)) {
            throw new InvalidTransferException(
                    "As contas de origem e destino devem ser diferentes."
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public AccountNumber getSourceAccount() {
        return sourceAccount;
    }

    public AccountNumber getDestinationAccount() {
        return destinationAccount;
    }

    public TransferAmount getTransferAmount() {
        return transferAmount;
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public BigDecimal getTotalAmount() {
        return transferAmount.getAmount().add(feeAmount);
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof TransferSchedule)) {
            return false;
        }

        TransferSchedule that = (TransferSchedule) object;

        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
