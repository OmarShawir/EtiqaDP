package com.etiqa.dp.user.dto;

import com.etiqa.dp.user.model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** PG-11 Edit profile. Email is not here: it cannot be changed. */
public class ProfileForm {

    @NotBlank(message = "Enter your full name.")
    @Size(max = 100, message = "Name is too long.")
    private String name;

    @NotBlank(message = "Enter your phone number.")
    @Pattern(regexp = "^(\\+?60|0)1[0-9]{8,9}$", message = "Enter a Malaysian mobile number, e.g. 0123456789.")
    private String phone;

    public static ProfileForm from(User u) {
        ProfileForm f = new ProfileForm();
        f.name = u.getName(); f.phone = u.getPhone();
        return f;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
