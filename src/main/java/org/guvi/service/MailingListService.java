package org.guvi.service;

import org.guvi.config.JwtUtil;
import org.guvi.config.SecurityUtil;
import org.guvi.dto.AddRemoveSubDTO;
import org.guvi.dto.CreateMailingList;
import org.guvi.dto.GetMailingListsResponse;
import org.guvi.error.BadRequestException;
import org.guvi.error.DuplicateResourceException;
import org.guvi.error.ResourceNotFoundException;
import org.guvi.model.MailingListModel;
import org.guvi.model.SubscriptionModel;
import org.guvi.model.UserModel;
import org.guvi.repo.MailingListRepository;
import org.guvi.repo.SubscriptionRepository;
import org.guvi.repo.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MailingListService {
    private final MailingListRepository mailingListRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final JwtUtil jwtUtil;

    public MailingListService(MailingListRepository mailingListRepository, UserRepository userRepository, SubscriptionRepository subscriptionRepository, JwtUtil jwtUtil) {
        this.mailingListRepository = mailingListRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.jwtUtil = jwtUtil;
    }

    public MailingListModel create(CreateMailingList req) {
        String name = normalize(req.getName());
        if(isBlank(name)){
            throw new BadRequestException("Name Cannot be blank");
        };
        String ownerId = normalize(req.getOwnerId());
        UserModel owner = userRepository.findById(ownerId).orElseThrow(() -> new ResourceNotFoundException("User not found:" +ownerId));
        if(mailingListRepository.existsByName(name)){
            throw new DuplicateResourceException("Mailing list '" +name+"' already exists.");
        }
        List<SubscriptionModel> subscribers = new ArrayList<>();
        MailingListModel mailingList = new MailingListModel(null, name, ownerId,true);
        MailingListModel created = mailingListRepository.save(mailingList);
        SubscriptionModel ownerSub = new SubscriptionModel(null,owner.getName(), owner.getEmail(), created.getId(),true);
        subscriptionRepository.save(ownerSub);
        return created;
    }

    public SubscriptionModel addSub(String id, AddRemoveSubDTO req){
        String ownerId = SecurityUtil.getCurrentUserId();
        String userEmail = normalize(req.getUserEmail());
        String mailingListId = normalize(id);
        MailingListModel mailingList = mailingListRepository.findById(mailingListId).orElseThrow(() -> new ResourceNotFoundException("Mailing List not found:" +mailingListId));
        if(!ownerId.equals(mailingList.getOwnerId())){
            throw new AccessDeniedException("You are not allowed to modify this mailing list");
        }
        Optional<SubscriptionModel> existingOpt =
                subscriptionRepository.findByEmailAndMailingListId(userEmail, mailingListId);
        SubscriptionModel userSubscription;

        if (existingOpt.isPresent()) {
            userSubscription = existingOpt.get();
            if (!userSubscription.isActive()) {
                userSubscription.setActive(true);
            } else {
                throw new BadRequestException("User is already an active subscriber");
            }
        }
        else {
            UserModel user = userRepository.findByEmailIgnoreCase(userEmail).orElseThrow(() -> new ResourceNotFoundException("User not found:" +userEmail));
            userSubscription = new SubscriptionModel(null, user.getName(), userEmail, mailingListId, true);
        }

        return subscriptionRepository.save(userSubscription);
    }

    public SubscriptionModel removeSub(String id, AddRemoveSubDTO req){
        String ownerId = SecurityUtil.getCurrentUserId();
        String userEmail = normalize(req.getUserEmail());
        String mailingListId = normalize(id);
        MailingListModel mailingList = mailingListRepository.findById(mailingListId).orElseThrow(() -> new ResourceNotFoundException("Mailing List not found:" +mailingListId));
        if(!ownerId.equals(mailingList.getOwnerId())){
            throw new AccessDeniedException("You are not allowed to modify this mailing list");
        }
        Optional<SubscriptionModel> existingOpt =
                subscriptionRepository.findByEmailAndMailingListId(userEmail, mailingListId);
        SubscriptionModel userSubscription;
        if(existingOpt.isPresent()){
            userSubscription = existingOpt.get();
            if(!userSubscription.isActive()){
                throw new BadRequestException("User is already unsubscribed");
            }
            else{
                userSubscription.setActive(false);
            }
        }
        else {
            throw new ResourceNotFoundException("Subscription does not exist");
        }
        subscriptionRepository.save(userSubscription);
        return userSubscription;
    }

    public List<GetMailingListsResponse> getAll() {
        List<MailingListModel> mailingLists = mailingListRepository.findAll();

        List<GetMailingListsResponse> responseList = new ArrayList<>();

        for (MailingListModel mailingList : mailingLists) {

            List<SubscriptionModel> subscriptions =
                    subscriptionRepository.findByMailingListIdAndActive(mailingList.getId(),true);

            GetMailingListsResponse response = new GetMailingListsResponse(mailingList.getId(),
                    mailingList.getName(),
                    mailingList.getOwnerId(),
                    mailingList.isActive(),
                    subscriptions
                    );

            responseList.add(response);
        }

        return responseList;
    }

    public GetMailingListsResponse getById(String id){
        String userID = SecurityUtil.getCurrentUserId();
        if(!userRepository.existsByIdAndActive(userID, true)){
            throw new AccessDeniedException("You don't have permission.");
        }
        String mailingListId = normalize(id);
        MailingListModel mailingList = mailingListRepository.findById(mailingListId).orElseThrow(()-> new ResourceNotFoundException("Mailing List does not exist"));
        List<SubscriptionModel> subscriptions = subscriptionRepository.findByMailingListIdAndActive(mailingListId,true);
        GetMailingListsResponse res = new GetMailingListsResponse(mailingListId,
                mailingList.getName(),
                mailingList.getOwnerId(),
                mailingList.isActive(),
                subscriptions);
        return res;
    }

    private String normalize(String s) {
        return s == null ? null : s.trim();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
