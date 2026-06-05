package com.example.identityService.service;

import com.example.identityService.dto.request.AuthenticationRequest;
import com.example.identityService.dto.request.IntrospectRequest;
import com.example.identityService.dto.request.LogoutRequest;
import com.example.identityService.dto.request.RefreshRequest;
import com.example.identityService.dto.response.AuthenticationResponse;
import com.example.identityService.dto.response.IntrospectResponse;
import com.example.identityService.dto.response.LogoutResponse;
import com.example.identityService.entity.User;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface IAuthenticationService {
    AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest);
    String generateToken(User user);
    String generateRefreshToken(User user, String accessTokenId);
    IntrospectResponse introSpect(IntrospectRequest introspectRequest) throws ParseException, JOSEException;
    LogoutResponse logout(LogoutRequest request);
    AuthenticationResponse refreshToken(RefreshRequest refreshRequest) throws ParseException, JOSEException ;
//    String generatePasswordResetToken(User user);
}
