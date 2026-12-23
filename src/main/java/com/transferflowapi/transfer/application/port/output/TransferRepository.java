package com.transferflowapi.transfer.application.port.output;

import com.transferflowapi.transfer.domain.model.TransferSchedule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepository {

    TransferSchedule save(TransferSchedule transferSchedule);

    Optional<TransferSchedule> findById(UUID transferId);

    List<TransferSchedule> findAll();
}
