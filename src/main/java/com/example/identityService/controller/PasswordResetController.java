package com.example.identityService.controller;

import com.example.identityService.dto.request.ForgotPasswordRequest;
import com.example.identityService.dto.request.ResetPasswordRequest;
import com.example.identityService.dto.response.APIResponse;
import com.example.identityService.dto.response.ForgotPasswordResponse;
import com.example.identityService.dto.response.ResetPasswordResponse;
import com.example.identityService.service.IForgotPasswordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/password")
public class PasswordResetController {
    private final IForgotPasswordService forgotPasswordService;

    public PasswordResetController(IForgotPasswordService forgotPasswordService) {
        this.forgotPasswordService = forgotPasswordService;
    }

    @PostMapping("/forgot-password")
    public APIResponse<ForgotPasswordResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return APIResponse.<ForgotPasswordResponse>builder()
                .result(forgotPasswordService.processRequestForgotPassword(request.getEmail()))
                .build();
    }

    @PostMapping("/reset-password")
    public APIResponse<ResetPasswordResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request){
        return APIResponse.<ResetPasswordResponse> builder()
                .result(forgotPasswordService.processRequestResetPassword(request.getToken(), request.getNewPassword()))
                .build();

    }
}
