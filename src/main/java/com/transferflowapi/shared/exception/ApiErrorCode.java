package com.transferflowapi.shared.exception;

import org.springframework.http.HttpStatus;

public enum ApiErrorCode {

    VALIDATION_ERROR(
            HttpStatus.BAD_REQUEST,
            "Erro de validação"
    ),

    INVALID_TRANSFER(
            HttpStatus.BAD_REQUEST,
            "Transferência inválida"
    ),

    INVALID_REQUEST_BODY(
            HttpStatus.BAD_REQUEST,
            "Corpo da requisição inválido"
    ),

    INVALID_PARAMETER(
            HttpStatus.BAD_REQUEST,
            "Parâmetro inválido"
    ),

    TRANSFER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Transferência não encontrada"
    ),

    RESOURCE_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Recurso não encontrado"
    ),

    METHOD_NOT_ALLOWED(
            HttpStatus.METHOD_NOT_ALLOWED,
            "Método HTTP não permitido"
    ),

    NOT_ACCEPTABLE(
            HttpStatus.NOT_ACCEPTABLE,
            "Formato de resposta não aceito"
    ),

    UNSUPPORTED_MEDIA_TYPE(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Formato de requisição não suportado"
    ),

    FEE_NOT_APPLICABLE(
            HttpStatus.UNPROCESSABLE_ENTITY,
            "Taxa não aplicável"
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Erro interno do servidor"
    );

    private final HttpStatus status;
    private final String title;

    ApiErrorCode(
            HttpStatus status,
            String title
    ) {
        this.status = status;
        this.title = title;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }
}
