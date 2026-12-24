package com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity;

import org.hibernate.annotations.Type;
import org.springframework.data.domain.Persistable;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "transfer_schedules",
        indexes = {
                @Index(
                        name = "idx_transfer_schedule_date",
                        columnList = "schedule_date"
                )
        }
)
public class TransferScheduleEntity
        implements Persistable<UUID> {

    @Id
    @Type(type = "uuid-char")
    @Column(
            name = "id",
            nullable = false,
            updatable = false,
            length = 36
    )
    private UUID id;

    @Column(
            name = "source_account",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String sourceAccount;

    @Column(
            name = "destination_account",
            nullable = false,
            updatable = false,
            length = 10
    )
    private String destinationAccount;

    @Column(
            name = "transfer_amount",
            nullable = false,
            updatable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal transferAmount;

    @Column(
            name = "fee_amount",
            nullable = false,
            updatable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal feeAmount;

    @Column(
            name = "transfer_date",
            nullable = false,
            updatable = false
    )
    private LocalDate transferDate;

    @Column(
            name = "schedule_date",
            nullable = false,
            updatable = false
    )
    private LocalDate scheduleDate;

    @Transient
    private boolean newEntity = true;

    protected TransferScheduleEntity() {
    }

    public TransferScheduleEntity(
            UUID id,
            String sourceAccount,
            String destinationAccount,
            BigDecimal transferAmount,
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

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    @PostLoad
    @PostPersist
    private void markNotNew() {
        this.newEntity = false;
    }

    public String getSourceAccount() {
        return sourceAccount;
    }

    public String getDestinationAccount() {
        return destinationAccount;
    }

    public BigDecimal getTransferAmount() {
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
}
