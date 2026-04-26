package org.guvi.dto;

import org.guvi.model.SubscriptionModel;

import java.util.List;

public class GetMailingListsResponse {
    private String id;
    private String name;
    private String ownerId;
    private Boolean active;
    private List<SubscriptionModel> subscriptions;

    public GetMailingListsResponse(String id, String name, String ownerId, Boolean active, List<SubscriptionModel> subscriptions) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.active = active;
        this.subscriptions = subscriptions;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<SubscriptionModel> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(List<SubscriptionModel> subscription) {
        this.subscriptions = subscription;
    }
}
