package org.guvi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.guvi.config.JwtUtil;
import org.guvi.dto.AddRemoveSubDTO;
import org.guvi.dto.CreateMailingList;
import org.guvi.dto.GetMailingListsResponse;
import org.guvi.model.MailingListModel;
import org.guvi.model.SubscriptionModel;
import org.guvi.service.MailingListService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MailingListController.class)
@AutoConfigureMockMvc(addFilters = false)
class MailingListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MailingListService mailingListService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void create_ShouldReturnCreatedMailingList() throws Exception {

        CreateMailingList request = new CreateMailingList();
        request.setName("Java List");
        request.setOwnerId("owner1");

        MailingListModel response =
                new MailingListModel(
                        "1",
                        "Java List",
                        "owner1",
                        true
                );

        when(mailingListService.create(any(CreateMailingList.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/mailinglists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Java List"))
                .andExpect(jsonPath("$.ownerId").value("owner1"));
    }

    @Test
    void addSubscriber_ShouldReturnSubscriber() throws Exception {

        AddRemoveSubDTO request = new AddRemoveSubDTO();
        request.setUserEmail("john@test.com");

        SubscriptionModel response = new SubscriptionModel();
        response.setId("1");
        response.setName("John");
        response.setEmail("john@test.com");
        response.setMailingListId("ml1");
        response.setActive(true);

        when(mailingListService.addSub(
                eq("1"),
                any(AddRemoveSubDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/mailinglists/1/sub")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@test.com"))
                .andExpect(jsonPath("$.mailingListId").value("ml1"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void removeSubscriber_ShouldReturnRemovedSubscriber() throws Exception {

        AddRemoveSubDTO request = new AddRemoveSubDTO();
        request.setUserEmail("john@test.com");

        SubscriptionModel response = new SubscriptionModel();
        response.setId("1");
        response.setName("John");
        response.setEmail("john@test.com");
        response.setMailingListId("ml1");
        response.setActive(false);

        when(mailingListService.removeSub(
                eq("1"),
                any(AddRemoveSubDTO.class)))
                .thenReturn(response);

        mockMvc.perform(delete("/api/mailinglists/1/sub")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@test.com"))
                .andExpect(jsonPath("$.mailingListId").value("ml1"))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void getAll_ShouldReturnAllMailingLists() throws Exception {

        GetMailingListsResponse response =
                new GetMailingListsResponse(
                        "1",
                        "Java List",
                        "owner1",
                        true,
                        Collections.emptyList()
                );

        when(mailingListService.getAll())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/mailinglists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].name").value("Java List"))
                .andExpect(jsonPath("$[0].ownerId").value("owner1"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void getById_ShouldReturnMailingList() throws Exception {

        GetMailingListsResponse response =
                new GetMailingListsResponse(
                        "1",
                        "Java List",
                        "owner1",
                        true,
                        Collections.emptyList()
                );

        when(mailingListService.getById("1"))
                .thenReturn(response);

        mockMvc.perform(get("/api/mailinglists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Java List"))
                .andExpect(jsonPath("$.ownerId").value("owner1"))
                .andExpect(jsonPath("$.active").value(true));
    }
}