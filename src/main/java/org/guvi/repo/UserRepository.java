package org.guvi.repo;

import org.guvi.model.UserModel;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<UserModel,String> {
    Optional<UserModel> findByEmailIgnoreCase(String email);
    boolean existsByIdAndActive(String Id, boolean active);
    boolean existsByEmailIgnoreCase(String email);
}
