package com.example.identityService.Enum;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public enum ErrorCode {
    INVALID_KEY(1005, "Invalid message key", HttpStatus.BAD_REQUEST),
    USERNAME_VALIDATE(1004, "UserName must be at least {min} characters", HttpStatus.BAD_REQUEST),
    USER_PASSWORD_VALIDATE(1003, "Password must be at least {min} characters", HttpStatus.BAD_REQUEST),
    UNCATEGORIZED_EXCEPTION(1002, "Uncategorized exception", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_EXISTED(1001, "User existed", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1001, "User does not existed", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    DELETED_USER(1007, "Deleted User is Successfully", HttpStatus.OK),
    TOKEN_INVALID(1008, "Token invalid", HttpStatus.BAD_REQUEST),
    LIST_EMPTY(1009, "List is Empty", HttpStatus.BAD_REQUEST),
    UNAUTHORIZATION(1010, "You do not have permission", HttpStatus.FORBIDDEN),
    PERMISSION_NOT_EXISTED(1011, "Permission does not exist", HttpStatus.NOT_FOUND),
    DELETED_PERMISSION(1012, "Deleted Permission is Successfully", HttpStatus.OK),
    OBJECTS_NULL(1013, "Object can not be empty", HttpStatus.NOT_FOUND),
    ROLE_NOT_EXISTED(1014, "Role does not exist", HttpStatus.NOT_FOUND),
    ROLE_EXISTED(1015, "Role existed", HttpStatus.BAD_REQUEST),
    INVALID_DOB(1016,"Your age must be at least {min}", HttpStatus.BAD_REQUEST),
    ACCOUNT_LOCKED(1017, "Account was locked", HttpStatus.LOCKED),
    TOKEN_NOT_EXIST(1018, "Token does not exist", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID(1019, "Email is Invalid", HttpStatus.BAD_REQUEST),
    TOKEN_ALREADY_USED(1020, "Token has already been used", HttpStatus.BAD_REQUEST),
    TOKEN_EXPIRED(1021, "Token has expired", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1022, "Email already exists, please use a different email", HttpStatus.BAD_REQUEST)
    ;

    ErrorCode(int code, String message, HttpStatusCode httpStatusCode) {
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }

    private int code;
    private String message;
    private HttpStatusCode httpStatusCode;

    public HttpStatusCode getHttpStatusCode() {
        return httpStatusCode;
    }

    public void setHttpStatusCode(HttpStatusCode httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
