package org.guvi.service;

import org.guvi.model.CampaignLogModel;
import org.guvi.model.CampaignModel;
import org.guvi.model.CampaignStatus;
import org.guvi.model.SubscriptionModel;
import org.guvi.repo.CampaignLogRepository;
import org.guvi.repo.CampaignRepository;
import org.guvi.repo.SubscriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchedulingServiceTest {

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private CampaignLogRepository campaignLogRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private SchedulingService schedulingService;

    private CampaignModel campaign;

    @BeforeEach
    void setUp() {
        campaign = new CampaignModel();
        campaign.setId("1L");
        campaign.setName("Test Campaign");
        campaign.setTargetMlId("100L");
        campaign.setStatus(CampaignStatus.SCHEDULED);
        campaign.setScheduledAt(Instant.now().minusSeconds(60));
    }

    @Test
    void processScheduledCampaigns_ShouldSendCampaign_WhenScheduledTimeReached() {

        SubscriptionModel sub1 = new SubscriptionModel();
        sub1.setEmail("user1@test.com");

        SubscriptionModel sub2 = new SubscriptionModel();
        sub2.setEmail("user2@test.com");

        when(campaignRepository.findByStatus(CampaignStatus.SCHEDULED))
                .thenReturn(List.of(campaign));

        when(subscriptionRepository.findByMailingListIdAndActive("100L", true))
                .thenReturn(List.of(sub1, sub2));

        schedulingService.processScheduledCampaigns();

        verify(campaignLogRepository, times(1))
                .save(any(CampaignLogModel.class));

        verify(campaignRepository, atLeastOnce())
                .save(campaign);

        assertEquals(CampaignStatus.SENT, campaign.getStatus());
    }

    @Test
    void processScheduledCampaigns_ShouldNotSendCampaign_WhenScheduledTimeNotReached() {

        campaign.setScheduledAt(Instant.now().plusSeconds(300));

        when(campaignRepository.findByStatus(CampaignStatus.SCHEDULED))
                .thenReturn(List.of(campaign));

        schedulingService.processScheduledCampaigns();

        verify(campaignLogRepository, never()).save(any());
        verify(subscriptionRepository, never())
                .findByMailingListIdAndActive(anyString(), anyBoolean());
    }

    @Test
    void processScheduledCampaigns_ShouldHandleNoSubscribers() {

        when(campaignRepository.findByStatus(CampaignStatus.SCHEDULED))
                .thenReturn(List.of(campaign));

        when(subscriptionRepository.findByMailingListIdAndActive("100L", true))
                .thenReturn(List.of());

        schedulingService.processScheduledCampaigns();

        verify(campaignLogRepository).save(any(CampaignLogModel.class));
        verify(campaignRepository).save(campaign);

        assertEquals(CampaignStatus.SENT, campaign.getStatus());
    }

    @Test
    void getAllLogs_ShouldReturnLogs() {

        CampaignLogModel log1 = mock(CampaignLogModel.class);
        CampaignLogModel log2 = mock(CampaignLogModel.class);

        when(campaignLogRepository.findAll())
                .thenReturn(List.of(log1, log2));

        List<CampaignLogModel> result = schedulingService.getAllLogs();

        assertEquals(2, result.size());
        verify(campaignLogRepository).findAll();
    }
}