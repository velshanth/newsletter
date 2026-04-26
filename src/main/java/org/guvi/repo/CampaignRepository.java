package org.guvi.repo;

import org.guvi.model.CampaignModel;
import org.guvi.model.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CampaignRepository extends MongoRepository<CampaignModel,String> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);
    List<CampaignModel> findByStatus(CampaignStatus status);
    Page<CampaignModel> findByStatus(CampaignStatus status, Pageable pageable);

    Page<CampaignModel> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<CampaignModel> findByStatusAndNameContainingIgnoreCase(
            CampaignStatus status, String name, Pageable pageable);
}
