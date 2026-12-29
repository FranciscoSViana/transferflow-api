package com.transferflowapi.shared.exception;

import com.transferflowapi.transfer.application.exception.TransferNotFoundException;
import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    private static final Logger ERROR_LOGGER =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    @ExceptionHandler(InvalidTransferException.class)
    public ResponseEntity<Object> handleInvalidTransfer(
            InvalidTransferException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                ApiErrorCode.INVALID_TRANSFER,
                exception.getMessage(),
                request.getRequestURI(),
                new HttpHeaders()
        );
    }

    @ExceptionHandler(FeeNotApplicableException.class)
    public ResponseEntity<Object> handleFeeNotApplicable(
            FeeNotApplicableException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                ApiErrorCode.FEE_NOT_APPLICABLE,
                exception.getMessage(),
                request.getRequestURI(),
                new HttpHeaders()
        );
    }

    @ExceptionHandler(TransferNotFoundException.class)
    public ResponseEntity<Object> handleTransferNotFound(
            TransferNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                ApiErrorCode.TRANSFER_NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI(),
                new HttpHeaders()
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        List<FieldErrorResponse> errors =
                exception.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error -> new FieldErrorResponse(
                                error.getField(),
                                error.getDefaultMessage()
                        ))
                        .sorted(
                                Comparator.comparing(
                                        FieldErrorResponse::getField
                                ).thenComparing(
                                        FieldErrorResponse::getMessage
                                )
                        )
                        .collect(Collectors.toList());

        ApiErrorResponse response =
                ApiErrorResponse.withErrors(
                        ApiErrorCode.VALIDATION_ERROR,
                        "Um ou mais campos da requisição são inválidos.",
                        getRequestPath(request),
                        errors
                );

        return createResponse(
                response,
                headers,
                HttpStatus.BAD_REQUEST
        );
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        return buildResponse(
                ApiErrorCode.INVALID_REQUEST_BODY,
                "O corpo da requisição está ausente, inválido "
                        + "ou contém campos não permitidos.",
                getRequestPath(request),
                headers
        );
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        return buildResponse(
                ApiErrorCode.INVALID_PARAMETER,
                "Um ou mais parâmetros possuem formato inválido.",
                getRequestPath(request),
                headers
        );
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(
            NoHandlerFoundException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        return buildResponse(
                ApiErrorCode.RESOURCE_NOT_FOUND,
                "O recurso solicitado não foi encontrado.",
                getRequestPath(request),
                headers
        );
    }

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        HttpHeaders responseHeaders = new HttpHeaders();

        responseHeaders.putAll(headers);

        Set<HttpMethod> supportedMethods =
                exception.getSupportedHttpMethods();

        if (supportedMethods != null
                && !supportedMethods.isEmpty()) {

            responseHeaders.setAllow(supportedMethods);
        }

        return buildResponse(
                ApiErrorCode.METHOD_NOT_ALLOWED,
                "O método HTTP informado não é permitido "
                        + "para este recurso.",
                getRequestPath(request),
                responseHeaders
        );
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        HttpHeaders responseHeaders = new HttpHeaders();

        responseHeaders.putAll(headers);

        List<MediaType> supportedMediaTypes =
                exception.getSupportedMediaTypes();

        if (!supportedMediaTypes.isEmpty()) {

            responseHeaders.setAccept(supportedMediaTypes);
        }

        return buildResponse(
                ApiErrorCode.UNSUPPORTED_MEDIA_TYPE,
                "O formato do conteúdo enviado não é suportado.",
                getRequestPath(request),
                responseHeaders
        );
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotAcceptable(
            HttpMediaTypeNotAcceptableException exception,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        return new ResponseEntity<>(
                null,
                headers,
                HttpStatus.NOT_ACCEPTABLE
        );
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            Object body,
            HttpHeaders headers,
            HttpStatus status,
            WebRequest request
    ) {
        ApiErrorCode errorCode;
        String detail;

        if (status.is5xxServerError()) {

            logInternalFailure(exception, status);

            errorCode = ApiErrorCode.INTERNAL_SERVER_ERROR;

            detail = "Não foi possível processar a solicitação.";

        } else {

            errorCode = ApiErrorCode.INVALID_PARAMETER;

            detail = "Não foi possível processar os parâmetros "
                    + "da requisição.";
        }

        ApiErrorResponse response =
                ApiErrorResponse.ofStatus(
                        errorCode,
                        status,
                        detail,
                        getRequestPath(request)
                );

        return createResponse(
                response,
                headers,
                status
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {
        logInternalFailure(
                exception,
                HttpStatus.INTERNAL_SERVER_ERROR
        );

        return buildResponse(
                ApiErrorCode.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro inesperado. Tente novamente mais tarde.",
                request.getRequestURI(),
                new HttpHeaders()
        );
    }

    private void logInternalFailure(
            Exception exception,
            HttpStatus status
    ) {
        ERROR_LOGGER.error(
                "Falha interna durante o processamento HTTP. "
                        + "status={}, exceptionType={}",
                status.value(),
                exception.getClass().getName()
        );
    }

    private ResponseEntity<Object> buildResponse(
            ApiErrorCode errorCode,
            String detail,
            String instance,
            HttpHeaders headers
    ) {
        ApiErrorResponse response =
                ApiErrorResponse.of(
                        errorCode,
                        detail,
                        instance
                );

        return createResponse(
                response,
                headers,
                errorCode.getStatus()
        );
    }

    private ResponseEntity<Object> createResponse(
            ApiErrorResponse response,
            HttpHeaders headers,
            HttpStatus status
    ) {
        HttpHeaders responseHeaders = new HttpHeaders();

        responseHeaders.putAll(headers);

        responseHeaders.setContentType(
                MediaType.APPLICATION_PROBLEM_JSON
        );

        return new ResponseEntity<>(
                response,
                responseHeaders,
                status
        );
    }

    private String getRequestPath(WebRequest request) {

        ServletWebRequest servletWebRequest =
                (ServletWebRequest) request;

        return servletWebRequest
                .getRequest()
                .getRequestURI();
    }
}
