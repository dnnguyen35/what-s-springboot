package com.example.abcxyz.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class RegisterRequest {

    @Email(message = "Email format invalid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password id required")
    private String password;
}
