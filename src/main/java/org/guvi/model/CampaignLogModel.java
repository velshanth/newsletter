package org.guvi.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "campaign_logs")
public class CampaignLogModel {

    @Id
    private String id;

    @Indexed
    private String campaignId;

    private int totalRecipients;

    private List<String> emails; // optional

    @Indexed
    private LocalDateTime sentAt;

    // Constructors
    public CampaignLogModel() {}

    public CampaignLogModel(String id, String campaignId, int totalRecipients,
                            List<String> emails, LocalDateTime sentAt) {
        this.id = id;
        this.campaignId = campaignId;
        this.totalRecipients = totalRecipients;
        this.emails = emails;
        this.sentAt = sentAt;
    }

    // Getters & Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(String campaignId) {
        this.campaignId = campaignId;
    }

    public int getTotalRecipients() {
        return totalRecipients;
    }

    public void setTotalRecipients(int totalRecipients) {
        this.totalRecipients = totalRecipients;
    }

    public List<String> getEmails() {
        return emails;
    }

    public void setEmails(List<String> emails) {
        this.emails = emails;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}