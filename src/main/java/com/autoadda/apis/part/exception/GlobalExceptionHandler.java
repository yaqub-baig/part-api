package com.autoadda.apis.part.exception;

import com.autoadda.apis.part.response.GenericResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.nio.file.AccessDeniedException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GenericResponse> handleValidation(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult ( ).getFieldErrors ( ).stream ( )
                .map ( err -> err.getField ( ) + ": " + err.getDefaultMessage ( ) ).collect ( Collectors.joining ( "; " ) );
        log.warn ( "Validation failed: {}", errors );
        return buildResponse (  HttpStatus.BAD_REQUEST, ErrorMessage.ERROR_VALIDATION_FAILED + ": " + errors );
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<GenericResponse> handleConstraintViolation(ConstraintViolationException ex) {
        log.warn ( "Constraint violation: {}", ex.getMessage ( ) );
        return buildResponse (  HttpStatus.BAD_REQUEST,
                ErrorMessage.ERROR_CONSTRAINT_VIOLATION + ": " + ex.getMessage ( ) );
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<GenericResponse> handleForbidden(ForbiddenException ex) {
        log.warn ( "Forbidden", ex );
        return buildResponse (  HttpStatus.FORBIDDEN, ErrorMessage.ERROR_FORBIDDEN );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<GenericResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String rootMessage = ex.getMostSpecificCause ( ).getMessage ( );
        if ( rootMessage != null ) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile ( "Data too long for column '([^']+)'" ).matcher ( rootMessage );
            if ( m.find ( ) ) {
                log.warn ( "Value too long for column {}", m.group ( 1 ) );
                return buildResponse (  HttpStatus.BAD_REQUEST, "Value too long for field '" + m.group ( 1 ) + "'" );
            }
        }
        log.error ( "Data integrity violation", ex );
        return buildResponse (  HttpStatus.CONFLICT, ErrorMessage.ERROR_DATA_INTEGRITY );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<GenericResponse> handleUnreadableJson(HttpMessageNotReadableException ex) {
        log.warn ( "Malformed request payload", ex );
        return buildResponse (  HttpStatus.BAD_REQUEST, ErrorMessage.ERROR_UNREADABLE_JSON );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<GenericResponse> handleMissingParams(MissingServletRequestParameterException ex) {
        String msg = ErrorMessage.ERROR_MISSING_PARAMETER + ": " + ex.getParameterName ( );
        log.warn ( msg, ex );
        return buildResponse (  HttpStatus.BAD_REQUEST, msg );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GenericResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        log.warn ( "Unsupported HTTP method", ex );
        return buildResponse (  HttpStatus.METHOD_NOT_ALLOWED, ErrorMessage.ERROR_METHOD_NOT_ALLOWED );
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<GenericResponse> handleEntityNotFound(EntityNotFoundException ex) {
        log.warn ( "Entity not found", ex );
        return buildResponse (  HttpStatus.NOT_FOUND, ErrorMessage.ERROR_NOT_FOUND );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GenericResponse> handleAccessDenied(AccessDeniedException ex) {
        log.warn ( "Access denied", ex );
        return buildResponse (  HttpStatus.FORBIDDEN, ErrorMessage.ERROR_FORBIDDEN );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GenericResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn ( "Illegal argument", ex );
        return buildResponse (  HttpStatus.BAD_REQUEST, ErrorMessage.ERROR_BAD_REQUEST );
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<GenericResponse> handleUnauthorized(UnauthorizedAccessException ex) {
        log.warn ( "Unauthorized access", ex );
        return buildResponse (  HttpStatus.UNAUTHORIZED, ErrorMessage.ERROR_UNAUTHORIZED );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GenericResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn ( "Resource not found", ex );
        return buildResponse (  HttpStatus.NOT_FOUND, ex.getMessage ( ) );
    }

    @ExceptionHandler(AlreadyExistException.class)
    public ResponseEntity<GenericResponse> handleAlreadyExist(AlreadyExistException ex) {
        log.warn ( "Already exist", ex );
        return buildResponse (  HttpStatus.CONFLICT, ex.getMessage ( ) );
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<GenericResponse> handleCustomerNotFound(CustomerNotFoundException ex) {
        log.warn ( "Customer not found", ex );
        return buildResponse (  HttpStatus.NOT_FOUND, ex.getMessage () );
    }

    @ExceptionHandler(GarageNotFoundException.class)
    public ResponseEntity<GenericResponse> handleGarageNotFound(GarageNotFoundException ex) {
        log.warn ( "Garage not found", ex );
        return buildResponse (  HttpStatus.NOT_FOUND, ErrorMessage.ERROR_NOT_FOUND );
    }

    @ExceptionHandler(MemberNotFoundException.class)
    public ResponseEntity<GenericResponse> handleMemberNotFound(MemberNotFoundException ex) {
        log.warn ( "Member not found", ex );
        return buildResponse (  HttpStatus.NOT_FOUND, ErrorMessage.ERROR_NOT_FOUND );
    }

    @ExceptionHandler(PaymentGatewayException.class)
    public ResponseEntity<GenericResponse> handlePaymentGateway(PaymentGatewayException ex) {
        log.error ( "Payment gateway error: {}", ex.getMessage ( ), ex );
        return buildResponse (  HttpStatus.BAD_GATEWAY, ex.getMessage ( ) );
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<GenericResponse> handleValidationException(ValidationException ex) {
        log.warn ( "Validation error: {}", ex.getMessage ( ) );
        return buildResponse (  HttpStatus.BAD_REQUEST, ex.getMessage ( ) );
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<GenericResponse> handleConflict(ConflictException ex) {
        log.warn ( "Conflict error", ex );
        return buildResponse (  HttpStatus.CONFLICT, ex.getMessage () );
    }

    @ExceptionHandler(UpstreamUnavailableException.class)
    public ResponseEntity<GenericResponse> handleUpstreamUnavailable(UpstreamUnavailableException ex) {
        log.warn ( "Upstream unavailable: {}", ex.getMessage ( ) );
        return buildResponse ( HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage ( ) );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GenericResponse> handleNoRoute(NoResourceFoundException ex, HttpServletRequest request) {
        String msg = "No endpoint " + request.getMethod ( ) + " " + request.getRequestURI ( );
        log.warn ( msg );
        return buildResponse ( HttpStatus.NOT_FOUND, msg );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponse> handleGenericException(Exception ex) {
        log.error ( "Unhandled exception", ex );
        return buildResponse ( HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessage.ERROR_INTERNAL_SERVER );
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<GenericResponse> handleNotFoundException(NotFoundException ex) {
        log.error ( "Unhandled exception", ex );
        return buildResponse (  HttpStatus.NOT_FOUND, ex.getMessage ( ) );
    }

    private ResponseEntity<GenericResponse> buildResponse( HttpStatus status, String message) {
        return ResponseEntity.status ( status ).body ( GenericResponse.builder ( ).status ( "failed" )
                .code ( String.valueOf ( status.value ( ) ) ).message ( message ).build ( ) );
    }
}