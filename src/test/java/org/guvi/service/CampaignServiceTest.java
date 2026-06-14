package org.guvi.service;

import org.guvi.dto.CreateCampaign;
import org.guvi.dto.ScheduleCampaignRequest;
import org.guvi.error.BadRequestException;
import org.guvi.error.DuplicateResourceException;
import org.guvi.error.ResourceNotFoundException;
import org.guvi.model.CampaignModel;
import org.guvi.model.CampaignStatus;
import org.guvi.repo.CampaignRepository;
import org.guvi.repo.MailingListRepository;
import org.guvi.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampaignServiceTest {

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private MailingListRepository mailingListRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CampaignService campaignService;

    @Test
    void create_ShouldCreateCampaignSuccessfully() {

        CreateCampaign req = new CreateCampaign();
        req.setName("Summer Sale");
        req.setSubject("Discount Offer");
        req.setContent("50% OFF");
        req.setTargetMlId("ml1");

        CampaignModel savedCampaign = new CampaignModel(
                "1",
                "Summer Sale",
                "Discount Offer",
                "50% OFF",
                "ml1",
                CampaignStatus.DRAFT
        );

        when(campaignRepository.existsByNameIgnoreCase("Summer Sale"))
                .thenReturn(false);

        when(mailingListRepository.existsByIdAndActive("ml1", true))
                .thenReturn(true);

        when(campaignRepository.save(any(CampaignModel.class)))
                .thenReturn(savedCampaign);

        CampaignModel result = campaignService.create(req);

        assertNotNull(result);
        assertEquals("Summer Sale", result.getName());
        assertEquals(CampaignStatus.DRAFT, result.getStatus());

        verify(campaignRepository).save(any(CampaignModel.class));
    }

    @Test
    void create_ShouldThrowException_WhenCampaignNameIsBlank() {

        CreateCampaign req = new CreateCampaign();
        req.setName(" ");
        req.setSubject("Subject");
        req.setContent("Content");
        req.setTargetMlId("ml1");

        assertThrows(
                BadRequestException.class,
                () -> campaignService.create(req)
        );

        verify(campaignRepository, never()).save(any());
    }

    @Test
    void create_ShouldThrowException_WhenCampaignAlreadyExists() {

        CreateCampaign req = new CreateCampaign();
        req.setName("Summer Sale");
        req.setSubject("Subject");
        req.setContent("Content");
        req.setTargetMlId("ml1");

        when(campaignRepository.existsByNameIgnoreCase("Summer Sale"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> campaignService.create(req)
        );

        verify(campaignRepository, never()).save(any());
    }

    @Test
    void create_ShouldThrowException_WhenMailingListNotFound() {

        CreateCampaign req = new CreateCampaign();
        req.setName("Summer Sale");
        req.setSubject("Subject");
        req.setContent("Content");
        req.setTargetMlId("ml1");

        when(campaignRepository.existsByNameIgnoreCase("Summer Sale"))
                .thenReturn(false);

        when(mailingListRepository.existsByIdAndActive("ml1", true))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> campaignService.create(req)
        );
    }

    @Test
    void update_ShouldUpdateCampaignSuccessfully() {

        CreateCampaign req = new CreateCampaign();
        req.setName("Updated Campaign");
        req.setSubject("Updated Subject");
        req.setContent("Updated Content");
        req.setTargetMlId("ml1");

        CampaignModel existing = new CampaignModel(
                "1",
                "Old Campaign",
                "Old Subject",
                "Old Content",
                "ml1",
                CampaignStatus.DRAFT
        );

        CampaignModel updated = new CampaignModel(
                "1",
                "Updated Campaign",
                "Updated Subject",
                "Updated Content",
                "ml1",
                CampaignStatus.DRAFT
        );

        when(campaignRepository.existsByNameIgnoreCaseAndIdNot(
                "Updated Campaign", "1"))
                .thenReturn(false);

        when(mailingListRepository.existsByIdAndActive("ml1", true))
                .thenReturn(true);

        when(campaignRepository.findById("1"))
                .thenReturn(Optional.of(existing));

        when(campaignRepository.save(any(CampaignModel.class)))
                .thenReturn(updated);

        CampaignModel result = campaignService.update("1", req);

        assertNotNull(result);
        assertEquals("Updated Campaign", result.getName());

        verify(campaignRepository).save(any(CampaignModel.class));
    }

    @Test
    void update_ShouldThrowException_WhenCampaignNotFound() {

        CreateCampaign req = new CreateCampaign();
        req.setName("Updated Campaign");
        req.setSubject("Updated Subject");
        req.setContent("Updated Content");
        req.setTargetMlId("ml1");

        when(campaignRepository.existsByNameIgnoreCaseAndIdNot(
                "Updated Campaign", "1"))
                .thenReturn(false);

        when(mailingListRepository.existsByIdAndActive("ml1", true))
                .thenReturn(true);

        when(campaignRepository.findById("1"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> campaignService.update("1", req)
        );
    }

    @Test
    void update_ShouldThrowException_WhenDuplicateCampaignExists() {

        CreateCampaign req = new CreateCampaign();
        req.setName("Updated Campaign");
        req.setSubject("Subject");
        req.setContent("Content");
        req.setTargetMlId("ml1");

        when(campaignRepository.existsByNameIgnoreCaseAndIdNot(
                "Updated Campaign", "1"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> campaignService.update("1", req)
        );
    }

    @Test
    void getCampaigns_ShouldReturnFilteredByStatusAndSearch() {

        PageRequest pageable = PageRequest.of(0, 10);

        Page<CampaignModel> page = new PageImpl<>(List.of(
                new CampaignModel(
                        "1",
                        "Summer Sale",
                        "Subject",
                        "Content",
                        "ml1",
                        CampaignStatus.DRAFT)
        ));

        when(campaignRepository.findByStatusAndNameContainingIgnoreCase(
                CampaignStatus.DRAFT,
                "Summer",
                pageable))
                .thenReturn(page);

        Page<CampaignModel> result =
                campaignService.getCampaigns(
                        CampaignStatus.DRAFT,
                        "Summer",
                        pageable);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getCampaigns_ShouldReturnAllCampaigns() {

        PageRequest pageable = PageRequest.of(0, 10);

        Page<CampaignModel> page = new PageImpl<>(List.of(
                new CampaignModel(
                        "1",
                        "Campaign",
                        "Subject",
                        "Content",
                        "ml1",
                        CampaignStatus.DRAFT)
        ));

        when(campaignRepository.findAll(pageable))
                .thenReturn(page);

        Page<CampaignModel> result =
                campaignService.getCampaigns(null, null, pageable);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void scheduleCampaign_ShouldScheduleSuccessfully() {

        Instant futureTime = Instant.now().plusSeconds(3600);

        ScheduleCampaignRequest req = new ScheduleCampaignRequest();
        req.setId("1");
        req.setScheduledTime(futureTime);

        CampaignModel campaign = new CampaignModel(
                "1",
                "Campaign",
                "Subject",
                "Content",
                "ml1",
                CampaignStatus.DRAFT
        );

        when(campaignRepository.findById("1"))
                .thenReturn(Optional.of(campaign));

        when(campaignRepository.save(any(CampaignModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CampaignModel result =
                campaignService.scheduleCampaign(req);

        assertEquals(
                CampaignStatus.SCHEDULED,
                result.getStatus()
        );

        assertEquals(
                futureTime,
                result.getScheduledAt()
        );
    }

    @Test
    void scheduleCampaign_ShouldThrowException_WhenTimeIsPast() {

        ScheduleCampaignRequest req = new ScheduleCampaignRequest();
        req.setId("1");
        req.setScheduledTime(
                Instant.now().minusSeconds(3600)
        );

        assertThrows(
                BadRequestException.class,
                () -> campaignService.scheduleCampaign(req)
        );
    }

    @Test
    void scheduleCampaign_ShouldThrowException_WhenCampaignNotFound() {

        ScheduleCampaignRequest req = new ScheduleCampaignRequest();
        req.setId("1");
        req.setScheduledTime(
                Instant.now().plusSeconds(3600)
        );

        when(campaignRepository.findById("1"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> campaignService.scheduleCampaign(req)
        );
    }
}