package com.example.identityService.controller;

import com.example.identityService.dto.request.AuthenticationRequest;
import com.example.identityService.dto.request.IntrospectRequest;
import com.example.identityService.dto.request.LogoutRequest;
import com.example.identityService.dto.request.RefreshRequest;
import com.example.identityService.dto.response.APIResponse;
import com.example.identityService.dto.response.AuthenticationResponse;
import com.example.identityService.dto.response.IntrospectResponse;
import com.example.identityService.dto.response.LogoutResponse;
import com.example.identityService.service.Impl.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.util.Objects;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/token")
    APIResponse<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest authenticationRequest){
        var result = authenticationService.authenticate(authenticationRequest);
        String message;
        if (Objects.isNull(result.getToken())){
            message = "token generate failed";
        }
        else {
            message = "token generate successfully";
        }
        return APIResponse.<AuthenticationResponse>builder()
                .result(AuthenticationResponse.builder()
                        .authenticated(result.isAuthenticated())
                        .token(result.getToken())
                        .refreshToken(result.getRefreshToken())
                        .message(message)
                        .build())
                .build();
    }

    @PostMapping("/introspect")
    public APIResponse<IntrospectResponse> verifyToken(@RequestBody IntrospectRequest introspectRequest) throws ParseException, JOSEException {
        var result = authenticationService.introSpect(introspectRequest);
        return APIResponse.<IntrospectResponse>builder().result(result).build();
    }

    @PostMapping("/logout")
    public APIResponse<LogoutResponse> logout(@RequestBody LogoutRequest logoutRequest){
        var result = authenticationService.logout(logoutRequest);
        return APIResponse.<LogoutResponse>builder().message(result.getMessage()).build();
    }

    @PostMapping("/refresh")
    public APIResponse<AuthenticationResponse> refreshToken(@RequestBody RefreshRequest refreshRequest) throws ParseException, JOSEException {
        var result = authenticationService.refreshToken(refreshRequest);
        return APIResponse.<AuthenticationResponse>builder().result(result).build();
    }
}
