package com.group.secondmind.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank(message = "Informe seu nome")
    @Size(max = 80)
    private String name;

    @NotBlank(message = "Informe seu e-mail")
    @Email(message = "Use um e-mail válido")
    private String email;

    @NotBlank(message = "Crie uma senha")
    @Size(min = 8, message = "A senha deve ter ao menos 8 caracteres")
    private String password;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
