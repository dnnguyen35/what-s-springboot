package com.example.abcxyz.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    RESOURCE_NOT_FOUND("%s not found", HttpStatus.NOT_FOUND),

    ALREADY_EXISTS("%s already exists", HttpStatus.CONFLICT),

    INVALID_INPUT("Data not valid", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD("Invalid password", HttpStatus.BAD_REQUEST),

    INVALID_ACCESSTOKEN("Invalid access token", HttpStatus.UNAUTHORIZED),
    EXPIRED_ACCESSTOKEN("Access token expired", HttpStatus.UNAUTHORIZED),
    INVALID_REFRESHTOKEN("Invalid refresh token", HttpStatus.UNAUTHORIZED),
    EXPIRED_REFRESHTOKEN("Refresh token expired", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED("Unauthorized", HttpStatus.UNAUTHORIZED),

    FORBIDDEN("Dont have permission", HttpStatus.FORBIDDEN),
    DISABLED_USER("User is disabled", HttpStatus.FORBIDDEN),

    METHOD_NOT_ALLOWED("Request method is not allowed", HttpStatus.METHOD_NOT_ALLOWED),

    INTERNAL_SERVER_ERROR("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String message;
    private final HttpStatus statusCode;

    private ErrorCode(String message, HttpStatus statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }
}
