package org.guvi.repo;

import org.guvi.model.MailingListModel;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MailingListRepository extends MongoRepository<MailingListModel,String> {
boolean existsByName(String name);
boolean existsByIdAndActive(String id, boolean active);
}
