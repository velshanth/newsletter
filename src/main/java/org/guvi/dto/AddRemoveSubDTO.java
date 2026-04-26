package org.guvi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AddRemoveSubDTO {
    @NotBlank(message = "User email must not be blank")
    @Email(message = "Invalid email format")
    private String userEmail;

    public AddRemoveSubDTO() {
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
}
