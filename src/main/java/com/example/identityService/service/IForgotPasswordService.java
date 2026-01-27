package com.example.identityService.service;

import com.example.identityService.dto.response.ForgotPasswordResponse;
import com.example.identityService.dto.response.ResetPasswordResponse;

public interface IForgotPasswordService {
    ForgotPasswordResponse processRequestForgotPassword(String email);
    ResetPasswordResponse processRequestResetPassword(String token, String newPassword);
}
