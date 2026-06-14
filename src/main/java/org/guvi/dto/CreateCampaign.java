package org.guvi.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateCampaign {
    @NotBlank(message = "Campaign name is required")
    private String name;
    @NotBlank(message = "Subject is required")
    private String subject;
    @NotBlank(message = "Content must not be empty")
    private String content;
    @NotBlank(message = "Target mailing list ID is required")
    private String targetMlId;

    public CreateCampaign(){

    }
    public CreateCampaign(String name, String subject, String content, String targetMlId) {
        this.name = name;
        this.subject = subject;
        this.content = content;
        this.targetMlId = targetMlId;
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
}
