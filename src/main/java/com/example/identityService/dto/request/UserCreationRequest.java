package com.example.identityService.dto.request;
import com.example.identityService.validator.DobConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreationRequest {
    @Size(min = 3, message = "USERNAME_VALIDATE")
    private String userName;

    @Size(min = 8, message = "USER_PASSWORD_VALIDATE")
    private String password;
    
    private String firstName;

    private String lastName;

    @Email(message = "EMAIL_INVALID")
    private String email;

    @DobConstraint(min=4, message = "INVALID_DOB")
    @DateTimeFormat
    private LocalDate dob;
}
