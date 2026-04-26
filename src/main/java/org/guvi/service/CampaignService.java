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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.security.DrbgParameters;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Service
public class CampaignService {
    private final CampaignRepository campaignRepository;
    private final MailingListRepository mailingListRepository;
    private final UserRepository userRepository;

    public CampaignService(CampaignRepository campaignRepository, MailingListRepository mailingListRepository, UserRepository userRepository) {
        this.campaignRepository = campaignRepository;
        this.mailingListRepository = mailingListRepository;
        this.userRepository = userRepository;
    }

    public CampaignModel create(CreateCampaign req){
       String campName = normalize(req.getName());
       if(isBlank(campName)){
           throw new BadRequestException("Campaign Name cannot be empty");
       }
       String campSubject = normalize(req.getSubject());
        if(isBlank(campSubject)){
            throw new BadRequestException("Campaign Subject cannot be empty");
        }
       String campContent = normalize(req.getContent());
        if(isBlank(campContent)){
            throw new BadRequestException("Campaign Content cannot be empty");
        }
       String targetMlId = normalize(req.getTargetMlId());
        if(isBlank(targetMlId)){
            throw new BadRequestException("Target mailing list ID cannot be empty");
        }
       if(campaignRepository.existsByNameIgnoreCase(campName)){
           throw new DuplicateResourceException("Campaign already exists with name: " +campName);
       }
       if(!mailingListRepository.existsByIdAndActive(targetMlId,true)){
           throw new ResourceNotFoundException("Please enter a valid mailing list id");
       }
       CampaignModel created = new CampaignModel(null, campName, campSubject,campContent, targetMlId, CampaignStatus.DRAFT);
       return campaignRepository.save(created);
    }

    public CampaignModel update(String id, CreateCampaign req){
        String campName = normalize(req.getName());
        if(isBlank(campName)){
            throw new BadRequestException("Campaign Name cannot be empty");
        }
        String campSubject = normalize(req.getSubject());
        if(isBlank(campSubject)){
            throw new BadRequestException("Campaign Subject cannot be empty");
        }
        String campContent = normalize(req.getContent());
        if(isBlank(campContent)){
            throw new BadRequestException("Campaign Content cannot be empty");
        }
        String targetMlId = normalize(req.getTargetMlId());
        if(isBlank(targetMlId)){
            throw new BadRequestException("Target mailing list ID cannot be empty");
        }
        if(campaignRepository.existsByNameIgnoreCaseAndIdNot(campName,id)){
            throw new DuplicateResourceException("Campaign already exists with name: " +campName);
        }
        if(!mailingListRepository.existsByIdAndActive(targetMlId,true)){
            throw new ResourceNotFoundException("Please enter a valid mailing list id");
        }
        CampaignModel existing = campaignRepository.findById(id).orElseThrow(() ->  new ResourceNotFoundException("Campaign is not found"));
        existing.setName(campName);
        existing.setSubject(campSubject);
        existing.setContent(campContent);
        existing.setTargetMlId(targetMlId);
        return campaignRepository.save(existing);
    }

    public Page<CampaignModel> getCampaigns(
            CampaignStatus status,
            String search,
            Pageable pageable) {

        if (status != null && search != null && !search.isBlank()) {
            return campaignRepository.findByStatusAndNameContainingIgnoreCase(
                    status, search, pageable);
        }

        if (status != null) {
            return campaignRepository.findByStatus(status, pageable);
        }

        if (search != null && !search.isBlank()) {
            return campaignRepository.findByNameContainingIgnoreCase(search, pageable);
        }

        return campaignRepository.findAll(pageable);
    }

    public CampaignModel scheduleCampaign(ScheduleCampaignRequest req) {

        Instant time = req.getScheduledTime();
        if (time == null || time.isBefore(Instant.now())) {
            throw new BadRequestException("Scheduled time cannot be in the past");
        }

        CampaignModel campaign = campaignRepository.findById(req.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));

        campaign.setScheduledAt(time);
        campaign.setStatus(CampaignStatus.SCHEDULED);

        return campaignRepository.save(campaign);
    }

    private String normalize(String s) {
        return s == null ? null : s.trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
