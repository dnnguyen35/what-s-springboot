package com.example.abcxyz.exception;

import com.example.abcxyz.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<?>> handleAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();

        log.info("AppException", exception);

        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(ApiResponse.error(
                                errorCode.getStatusCode().value(),
                                errorCode.name(),
                                exception.getMessage()
                        )
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationException(MethodArgumentNotValidException exception) {
        List<String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        log.info("MethodArgumentNotValidException", exception);

        return ResponseEntity
                .status(ErrorCode.INVALID_INPUT.getStatusCode())
                .body(ApiResponse.validationError(
                                ErrorCode.INVALID_INPUT.getStatusCode().value(),
                                ErrorCode.INVALID_INPUT.name(),
                                ErrorCode.INVALID_INPUT.getMessage(),
                                errors
                        )
                );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDeniedException(AccessDeniedException exception) {
        log.warn("AccessDeniedException", exception);

        return ResponseEntity
                .status(ErrorCode.FORBIDDEN.getStatusCode())
                .body(ApiResponse.error(
                        ErrorCode.FORBIDDEN.getStatusCode().value(),
                        ErrorCode.FORBIDDEN.name(),
                        ErrorCode.FORBIDDEN.getMessage()
                ));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<?>> handleHttpMethodNotSupported(HttpRequestMethodNotSupportedException exception) {
        log.info("HttpMethodNotSupported", exception);

        return ResponseEntity
                .status(ErrorCode.METHOD_NOT_ALLOWED.getStatusCode())
                .body(ApiResponse.error(
                        ErrorCode.METHOD_NOT_ALLOWED.getStatusCode().value(),
                        ErrorCode.METHOD_NOT_ALLOWED.name(),
                        ErrorCode.METHOD_NOT_ALLOWED.getMessage()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleException(Exception exception) {
        log.error("Exception", exception);

        return ResponseEntity
                .status(ErrorCode.INTERNAL_SERVER_ERROR.getStatusCode())
                .body(ApiResponse.error(
                                ErrorCode.INTERNAL_SERVER_ERROR.getStatusCode().value(),
                                ErrorCode.INTERNAL_SERVER_ERROR.name(),
                                ErrorCode.INTERNAL_SERVER_ERROR.getMessage()
                        )
                );
    }
}
