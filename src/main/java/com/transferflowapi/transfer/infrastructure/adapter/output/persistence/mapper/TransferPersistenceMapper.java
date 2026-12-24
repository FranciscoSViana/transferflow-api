package com.transferflowapi.transfer.infrastructure.adapter.output.persistence.mapper;

import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity.TransferScheduleEntity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class TransferPersistenceMapper {

    public TransferScheduleEntity toEntity(
            TransferSchedule transferSchedule
    ) {

        Objects.requireNonNull(
                transferSchedule,
                "O agendamento é obrigatório."
        );

        return new TransferScheduleEntity(
                transferSchedule.getId(),
                transferSchedule.getSourceAccount().getNumber(),
                transferSchedule.getDestinationAccount().getNumber(),
                transferSchedule.getTransferAmount().getAmount(),
                transferSchedule.getFeeAmount(),
                transferSchedule.getTransferDate(),
                transferSchedule.getScheduleDate()
        );
    }

    public TransferSchedule toDomain(
            TransferScheduleEntity entity
    ) {

        Objects.requireNonNull(
                entity,
                "A entidade de persistência é obrigatória."
        );

        return TransferSchedule.restore(
                entity.getId(),
                new AccountNumber(
                        entity.getSourceAccount()
                ),
                new AccountNumber(
                        entity.getDestinationAccount()
                ),
                new TransferAmount(
                        entity.getTransferAmount()
                ),
                entity.getFeeAmount(),
                entity.getTransferDate(),
                entity.getScheduleDate()
        );
    }
}
