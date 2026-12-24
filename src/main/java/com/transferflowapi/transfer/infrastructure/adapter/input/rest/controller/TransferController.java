package com.transferflowapi.transfer.infrastructure.adapter.input.rest.controller;

import com.transferflowapi.shared.exception.ApiErrorResponse;
import com.transferflowapi.transfer.application.port.input.CreateTransferInputPort;
import com.transferflowapi.transfer.application.port.input.FindTransferInputPort;
import com.transferflowapi.transfer.application.port.input.ListTransfersInputPort;
import com.transferflowapi.transfer.application.port.input.SimulateTransferFeeInputPort;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.mapper.TransferRestMapper;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.CreateTransferRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.SimulateTransferFeeRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.response.TransferFeeSimulationResponse;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.response.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Tag(
        name = "Transferências",
        description = "Agendamento, simulação de taxas e consulta de transferências financeiras."
)
@RestController
@RequestMapping(
        value = "/api/v1/transfers",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class TransferController {

    private final CreateTransferInputPort createTransferInputPort;

    private final ListTransfersInputPort listTransfersInputPort;

    private final FindTransferInputPort findTransferInputPort;

    private final SimulateTransferFeeInputPort simulateTransferFeeInputPort;

    private final TransferRestMapper transferRestMapper;

    public TransferController(
            CreateTransferInputPort createTransferInputPort,
            ListTransfersInputPort listTransfersInputPort,
            FindTransferInputPort findTransferInputPort,
            SimulateTransferFeeInputPort simulateTransferFeeInputPort,
            TransferRestMapper transferRestMapper
    ) {
        this.createTransferInputPort = Objects.requireNonNull(
                createTransferInputPort,
                "A porta de criação de agendamentos é obrigatória."
        );

        this.listTransfersInputPort = Objects.requireNonNull(
                listTransfersInputPort,
                "A porta de listagem de agendamentos é obrigatória."
        );

        this.findTransferInputPort = Objects.requireNonNull(
                findTransferInputPort,
                "A porta de consulta de agendamentos é obrigatória."
        );

        this.simulateTransferFeeInputPort = Objects.requireNonNull(
                simulateTransferFeeInputPort,
                "A porta de simulação de taxas é obrigatória."
        );

        this.transferRestMapper = Objects.requireNonNull(
                transferRestMapper,
                "O mapper REST é obrigatório."
        );
    }

    @Operation(
            operationId = "createTransfer",
            summary = "Criar agendamento de transferência",
            description = "Valida os dados, calcula a taxa financeira e registra o agendamento. "
                    + "A data de agendamento e a taxa são determinadas pelo servidor. "
                    + "A operação não realiza movimentação financeira real."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Agendamento criado com sucesso.",
                    headers = @Header(
                            name = "Location",
                            description = "URI do agendamento criado.",
                            schema = @Schema(
                                    type = "string",
                                    format = "uri"
                            )
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = TransferResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou corpo da requisição incorreto.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "406",
                    description = "Formato de resposta não aceito.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "415",
                    description = "Formato de conteúdo não suportado.",
                    headers = @Header(
                            name = "Accept",
                            description = "Formatos de conteúdo suportados.",
                            schema = @Schema(
                                    type = "string",
                                    example = "application/json"
                            )
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Não existe taxa aplicável ao prazo informado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno inesperado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<TransferResponse> createTransfer(
            @Valid @RequestBody CreateTransferRequest request
    ) {
        TransferResult result = createTransferInputPort.execute(
                transferRestMapper.toCommand(request)
        );

        TransferResponse response = transferRestMapper.toResponse(
                result
        );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @Operation(
            operationId = "listTransfers",
            summary = "Consultar extrato de agendamentos",
            description = "Retorna todos os agendamentos registrados, "
                    + "ordenados pela data de agendamento em ordem decrescente. "
                    + "Retorna uma lista vazia quando não existem registros."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Extrato consultado com sucesso.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = TransferResponse.class
                                    )
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "406",
                    description = "Formato de resposta não aceito.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno inesperado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping
    public ResponseEntity<List<TransferResponse>> listTransfers() {

        List<TransferResult> results =
                listTransfersInputPort.execute();

        List<TransferResponse> responses =
                transferRestMapper.toResponseList(results);

        return ResponseEntity.ok(responses);
    }

    @Operation(
            operationId = "findTransfer",
            summary = "Consultar agendamento por identificador",
            description = "Localiza um agendamento pelo seu identificador UUID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Agendamento encontrado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = TransferResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador com formato inválido.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Agendamento não encontrado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "406",
                    description = "Formato de resposta não aceito.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno inesperado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> findTransfer(
            @Parameter(
                    description = "Identificador único do agendamento.",
                    required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000"
            )
            @PathVariable("id") UUID id
    ) {
        TransferResult result =
                findTransferInputPort.execute(id);

        TransferResponse response =
                transferRestMapper.toResponse(result);

        return ResponseEntity.ok(response);
    }

    @Operation(
            operationId = "simulateTransferFee",
            summary = "Simular taxa financeira",
            description = "Calcula a taxa, a alíquota percentual, o componente fixo "
                    + "e o valor total da transferência. "
                    + "A simulação não cria registros no banco de dados."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Simulação realizada com sucesso.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = TransferFeeSimulationResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou corpo da requisição incorreto.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "406",
                    description = "Formato de resposta não aceito.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "415",
                    description = "Formato de conteúdo não suportado.",
                    headers = @Header(
                            name = "Accept",
                            description = "Formatos de conteúdo suportados.",
                            schema = @Schema(
                                    type = "string",
                                    example = "application/json"
                            )
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Não existe taxa aplicável ao prazo informado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno inesperado.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping(
            value = "/simulation",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<TransferFeeSimulationResponse> simulateTransferFee(
            @Valid @RequestBody SimulateTransferFeeRequest request
    ) {
        TransferFeeSimulationResult result =
                simulateTransferFeeInputPort.execute(
                        transferRestMapper.toCommand(request)
                );

        TransferFeeSimulationResponse response =
                transferRestMapper.toResponse(result);

        return ResponseEntity.ok(response);
    }
}
