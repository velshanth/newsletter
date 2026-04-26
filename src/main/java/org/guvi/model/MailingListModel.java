package org.guvi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Document(collection = "mailing_lists")
public class MailingListModel {

    @Id
    private String id;

    @NotBlank(message = "Mailing list name must not be blank")
    @Size(max = 100, message = "Mailing list name must be less than 100 characters")
    @Indexed
    private String name;

    @NotBlank(message = "Owner ID must not be blank")
    @Indexed
    private String ownerId;

    @NotNull(message = "Active status must not be null")
    @Indexed
    private Boolean active;
    public MailingListModel(String id, String name, String ownerId, Boolean active) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Boolean isActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
