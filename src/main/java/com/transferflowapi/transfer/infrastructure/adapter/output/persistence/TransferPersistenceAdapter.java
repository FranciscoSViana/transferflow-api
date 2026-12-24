package com.transferflowapi.transfer.infrastructure.adapter.output.persistence;

import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity.TransferScheduleEntity;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.mapper.TransferPersistenceMapper;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.repository.TransferJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class TransferPersistenceAdapter
        implements TransferRepository {

    private final TransferJpaRepository jpaRepository;
    private final TransferPersistenceMapper mapper;

    public TransferPersistenceAdapter(
            TransferJpaRepository jpaRepository,
            TransferPersistenceMapper mapper
    ) {
        this.jpaRepository = Objects.requireNonNull(
                jpaRepository,
                "O repositório JPA é obrigatório."
        );

        this.mapper = Objects.requireNonNull(
                mapper,
                "O mapeador de persistência é obrigatório."
        );
    }

    @Override
    @Transactional
    public TransferSchedule save(
            TransferSchedule transferSchedule
    ) {

        TransferScheduleEntity entity =
                mapper.toEntity(transferSchedule);

        TransferScheduleEntity savedEntity =
                jpaRepository.saveAndFlush(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransferSchedule> findById(
            UUID transferId
    ) {

        return jpaRepository.findById(transferId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransferSchedule> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toUnmodifiableList());
    }
}
