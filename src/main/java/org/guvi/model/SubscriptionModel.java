package org.guvi.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;

@Document(collection = "subscriptions")
@CompoundIndex(name = "email_ml_unique_idx", def = "{'email': 1, 'mailingListId': 1}", unique = true)
public class SubscriptionModel {

    @Id
    private String id;

    @NotBlank(message = "Subscriber name must not be blank")
    @Size(max = 100, message = "Name must be less than 100 characters")
    private String name;

    @NotBlank(message = "Email must not be blank")
    @Email(message = "Invalid email format")
    @Indexed
    private String email;

    @NotBlank(message = "Mailing list ID must not be blank")
    @Indexed
    private String mailingListId;

    private boolean active;

    public SubscriptionModel(){

    }

    public SubscriptionModel(String id, String name, String email, String mailingListId, boolean active) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.mailingListId = mailingListId;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMailingListId() {
        return mailingListId;
    }

    public void setMailingListId(String mailingListId) {
        this.mailingListId = mailingListId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
