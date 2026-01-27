package com.example.identityService.service;

public interface IEmailService {
    void send(String to, String subject, String content);
}
