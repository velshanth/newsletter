package org.guvi.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateMailingList {
    @NotBlank(message = "Mailing list name must not be blank")
    private String name;
    @NotBlank(message = "Owner ID must not be blank")
    private String ownerId;

    public CreateMailingList() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }
}
