package org.guvi.service;

import org.guvi.model.*;
import org.guvi.repo.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SchedulingService {

    private final CampaignRepository campaignRepository;
    private final CampaignLogRepository campaignLogRepository;
    private final SubscriptionRepository subscriptionRepository;

    public SchedulingService(CampaignRepository campaignRepository, CampaignLogRepository campaignLogRepository, SubscriptionRepository subscriptionRepository) {
        this.campaignRepository = campaignRepository;
        this.campaignLogRepository = campaignLogRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Scheduled(fixedRate = 60000)
    public void processScheduledCampaigns() {

        List<CampaignModel> campaigns =
                campaignRepository.findByStatus(CampaignStatus.SCHEDULED);

        Instant now = Instant.now();

        for (CampaignModel campaign : campaigns) {

            if (campaign.getScheduledAt() != null &&
                    !campaign.getScheduledAt().isAfter(now)) {

                sendCampaign(campaign);
            }
        }
    }

    private void sendCampaign(CampaignModel campaign) {
        List<SubscriptionModel> subs = subscriptionRepository.findByMailingListIdAndActive(campaign.getTargetMlId(),true);
        if (subs.isEmpty()) {
            System.out.println("No active subscribers for campaign: " + campaign.getName());
        }
        List<String> emails = new ArrayList<>();
        for (SubscriptionModel sub : subs) {
            System.out.println("Sending email to: " + sub.getEmail());
            emails.add(sub.getEmail());
        }
        CampaignLogModel log = new CampaignLogModel(
                null,
                campaign.getId(),
                emails.size(),
                emails,
                LocalDateTime.now()
        );
        campaignLogRepository.save(log);
        campaign.setStatus(CampaignStatus.SENT);
        campaignRepository.save(campaign);
    }

    public List<CampaignLogModel> getAllLogs() {
        return campaignLogRepository.findAll();
    }
}
