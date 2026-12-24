package com.transferflowapi.transfer.infrastructure.adapter.output.persistence.repository;

import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity.TransferScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransferJpaRepository
        extends JpaRepository<TransferScheduleEntity, UUID> {
}
