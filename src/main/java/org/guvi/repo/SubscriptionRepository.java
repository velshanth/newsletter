package org.guvi.repo;

import org.guvi.model.SubscriptionModel;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends MongoRepository<SubscriptionModel,String> {
    Optional<SubscriptionModel> findByEmailAndMailingListId(String email, String mailingListId);
    List<SubscriptionModel> findByMailingListId(String mailingListId);
    List<SubscriptionModel> findByMailingListIdAndActive(String mailingListId, boolean active);
}
