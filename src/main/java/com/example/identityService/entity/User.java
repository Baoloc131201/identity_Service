package com.example.identityService.entity;

import com.example.identityService.Enum.AccountStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String userName;

    private String password;

    private String firstName;

    private String lastName;

    private String email;

    private LocalDate dob;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Column(name = "failedLoginAttempts")
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "lockUntil")
    private LocalDateTime lockUntil;

    @ManyToMany
    Set<Role> role;
}
