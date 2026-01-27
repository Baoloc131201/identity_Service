package com.example.identityService.dto.response;

import com.example.identityService.Enum.AccountStatus;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {
    private String id;

    private String userName;

    private String firstName;

    private String lastName;

    private LocalDate dob;

    private String email;

    private AccountStatus status;

    private Integer failedLoginAttempts;

    private LocalDateTime lockUntil;

    private Set<RoleResponse> role;
}
