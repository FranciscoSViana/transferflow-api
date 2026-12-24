package com.transferflowapi.transfer.infrastructure.configuration;

import com.transferflowapi.transfer.application.port.input.CreateTransferInputPort;
import com.transferflowapi.transfer.application.port.input.FindTransferInputPort;
import com.transferflowapi.transfer.application.port.input.ListTransfersInputPort;
import com.transferflowapi.transfer.application.port.input.SimulateTransferFeeInputPort;
import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.usecase.CreateTransferUseCase;
import com.transferflowapi.transfer.application.usecase.FindTransferUseCase;
import com.transferflowapi.transfer.application.usecase.ListTransfersUseCase;
import com.transferflowapi.transfer.application.usecase.SimulateTransferFeeUseCase;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration(proxyBeanMethods = false)
public class TransferConfiguration {

    @Bean
    public Clock applicationClock(
            @Value("${transferflow.fuso-horario}")
            String timeZone
    ) {
        return Clock.system(
                ZoneId.of(timeZone)
        );
    }

    @Bean
    public TransferFeeCalculator transferFeeCalculator() {
        return new TransferFeeCalculator();
    }

    @Bean
    public CreateTransferInputPort createTransferInputPort(
            TransferRepository transferRepository,
            TransferFeeCalculator feeCalculator,
            Clock applicationClock
    ) {
        return new CreateTransferUseCase(
                transferRepository,
                feeCalculator,
                applicationClock
        );
    }

    @Bean
    public ListTransfersInputPort listTransfersInputPort(
            TransferRepository transferRepository
    ) {
        return new ListTransfersUseCase(
                transferRepository
        );
    }

    @Bean
    public FindTransferInputPort findTransferInputPort(
            TransferRepository transferRepository
    ) {
        return new FindTransferUseCase(
                transferRepository
        );
    }

    @Bean
    public SimulateTransferFeeInputPort simulateTransferFeeInputPort(
            TransferFeeCalculator feeCalculator,
            Clock applicationClock
    ) {
        return new SimulateTransferFeeUseCase(
                feeCalculator,
                applicationClock
        );
    }
}
