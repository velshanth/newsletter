package org.guvi.repo;

import org.guvi.model.CampaignLogModel;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CampaignLogRepository extends MongoRepository<CampaignLogModel,String> {
}
