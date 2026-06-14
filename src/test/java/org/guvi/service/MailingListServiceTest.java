package org.guvi.service;

import org.guvi.config.JwtUtil;
import org.guvi.config.SecurityUtil;
import org.guvi.dto.AddRemoveSubDTO;
import org.guvi.dto.CreateMailingList;
import org.guvi.dto.GetMailingListsResponse;
import org.guvi.model.MailingListModel;
import org.guvi.model.SubscriptionModel;
import org.guvi.model.UserModel;
import org.guvi.repo.MailingListRepository;
import org.guvi.repo.SubscriptionRepository;
import org.guvi.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MailingListServiceTest {

    @Mock
    private MailingListRepository mailingListRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private MailingListService mailingListService;

    @Test
    void create_ShouldCreateMailingListSuccessfully() {

        CreateMailingList req = new CreateMailingList();
        req.setName("Java List");
        req.setOwnerId("owner1");

        UserModel owner = new UserModel();
        owner.setId("owner1");
        owner.setName("John");
        owner.setEmail("john@test.com");

        MailingListModel savedList =
                new MailingListModel("1",
                        "Java List",
                        "owner1",
                        true);

        when(userRepository.findById("owner1"))
                .thenReturn(Optional.of(owner));

        when(mailingListRepository.existsByName("Java List"))
                .thenReturn(false);

        when(mailingListRepository.save(any(MailingListModel.class)))
                .thenReturn(savedList);

        MailingListModel result = mailingListService.create(req);

        assertNotNull(result);
        assertEquals("Java List", result.getName());

        verify(mailingListRepository)
                .save(any(MailingListModel.class));
    }

    @Test
    void addSub_ShouldAddNewSubscriber() {

        AddRemoveSubDTO req = new AddRemoveSubDTO();
        req.setUserEmail("user@test.com");

        MailingListModel mailingList =
                new MailingListModel("1",
                        "Java",
                        "owner1",
                        true);

        UserModel user = new UserModel();
        user.setName("Alex");
        user.setEmail("user@test.com");

        SubscriptionModel savedSub =
                new SubscriptionModel(null,
                        "Alex",
                        "user@test.com",
                        "1",
                        true);

        try (MockedStatic<SecurityUtil> mocked =
                     mockStatic(SecurityUtil.class)) {

            mocked.when(SecurityUtil::getCurrentUserId)
                    .thenReturn("owner1");

            when(mailingListRepository.findById("1"))
                    .thenReturn(Optional.of(mailingList));

            when(subscriptionRepository
                    .findByEmailAndMailingListId(
                            "user@test.com",
                            "1"))
                    .thenReturn(Optional.empty());

            when(userRepository.findByEmailIgnoreCase(
                    "user@test.com"))
                    .thenReturn(Optional.of(user));

            when(subscriptionRepository.save(any()))
                    .thenReturn(savedSub);

            SubscriptionModel result =
                    mailingListService.addSub("1", req);

            assertNotNull(result);
            assertEquals("user@test.com",
                    result.getEmail());

            verify(subscriptionRepository)
                    .save(any(SubscriptionModel.class));
        }
    }

    @Test
    void removeSub_ShouldDeactivateSubscriber() {

        AddRemoveSubDTO req = new AddRemoveSubDTO();
        req.setUserEmail("user@test.com");

        MailingListModel mailingList =
                new MailingListModel("1",
                        "Java",
                        "owner1",
                        true);

        SubscriptionModel sub =
                new SubscriptionModel(null,
                        "Alex",
                        "user@test.com",
                        "1",
                        true);

        try (MockedStatic<SecurityUtil> mocked =
                     mockStatic(SecurityUtil.class)) {

            mocked.when(SecurityUtil::getCurrentUserId)
                    .thenReturn("owner1");

            when(mailingListRepository.findById("1"))
                    .thenReturn(Optional.of(mailingList));

            when(subscriptionRepository
                    .findByEmailAndMailingListId(
                            "user@test.com",
                            "1"))
                    .thenReturn(Optional.of(sub));

            SubscriptionModel result =
                    mailingListService.removeSub("1", req);

            assertFalse(result.isActive());

            verify(subscriptionRepository)
                    .save(sub);
        }
    }

    @Test
    void getAll_ShouldReturnAllMailingLists() {

        MailingListModel ml =
                new MailingListModel("1",
                        "Java",
                        "owner1",
                        true);

        SubscriptionModel sub =
                new SubscriptionModel(null,
                        "Alex",
                        "user@test.com",
                        "1",
                        true);

        when(mailingListRepository.findAll())
                .thenReturn(List.of(ml));

        when(subscriptionRepository
                .findByMailingListIdAndActive(
                        "1",
                        true))
                .thenReturn(List.of(sub));

        List<GetMailingListsResponse> result =
                mailingListService.getAll();

        assertEquals(1, result.size());
        assertEquals("Java",
                result.get(0).getName());
    }

    @Test
    void getById_ShouldReturnMailingList() {

        MailingListModel ml =
                new MailingListModel("1",
                        "Java",
                        "owner1",
                        true);

        SubscriptionModel sub =
                new SubscriptionModel(null,
                        "Alex",
                        "user@test.com",
                        "1",
                        true);

        try (MockedStatic<SecurityUtil> mocked =
                     mockStatic(SecurityUtil.class)) {

            mocked.when(SecurityUtil::getCurrentUserId)
                    .thenReturn("owner1");

            when(userRepository.existsByIdAndActive(
                    "owner1",
                    true))
                    .thenReturn(true);

            when(mailingListRepository.findById("1"))
                    .thenReturn(Optional.of(ml));

            when(subscriptionRepository
                    .findByMailingListIdAndActive(
                            "1",
                            true))
                    .thenReturn(List.of(sub));

            GetMailingListsResponse result =
                    mailingListService.getById("1");

            assertEquals("Java",
                    result.getName());

            assertEquals(1,
                    result.getSubscriptions().size());
        }
    }
}