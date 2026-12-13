package com.etiqa.dp.user.dto;

import jakarta.validation.constraints.*;

public class RegisterForm {

    @NotBlank(message = "Enter your full name.")
    @Size(max = 100, message = "Name is too long.")
    private String name;

    @NotBlank(message = "Enter your email.")
    @Email(message = "Enter a valid email address.")
    private String email;

    @NotBlank(message = "Enter your phone number.")
    @Pattern(regexp = "^(\\+?60|0)1[0-9]{8,9}$", message = "Enter a Malaysian mobile number, e.g. 0123456789.")
    private String phone;

    @NotBlank(message = "Choose a password.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
             message = "Use at least 8 characters with a letter and a number.")
    private String password;

    @NotBlank(message = "Repeat your password.")
    private String confirmPassword;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
