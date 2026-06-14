package org.guvi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Document(collection = "campaigns")
public class CampaignModel {

    @Id
    private String id;

    @NotBlank(message = "Campaign name must not be blank")
    private String name;

    @NotBlank(message = "Subject must not be blank")
    private String subject;

    @NotBlank(message = "Content must not be blank")
    private String content;

    @NotBlank(message = "Target mailing list ID must not be blank")
    @Indexed
    private String targetMlId;

    @NotNull(message = "Campaign status must not be null")
    @Indexed
    private CampaignStatus status;

    @Indexed
    private Instant scheduledAt;

    public CampaignModel(){
    }
    public CampaignModel(String id, String name, String subject, String content, String targetMlId, CampaignStatus status) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.content = content;
        this.targetMlId = targetMlId;
        this.status = status;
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

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTargetMlId() {
        return targetMlId;
    }

    public void setTargetMlId(String targetMlId) {
        this.targetMlId = targetMlId;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public void setStatus(CampaignStatus status) {
        this.status = status;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(Instant scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
