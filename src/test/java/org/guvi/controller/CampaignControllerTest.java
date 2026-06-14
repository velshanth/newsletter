package org.guvi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.guvi.config.JwtUtil;
import org.guvi.dto.CreateCampaign;
import org.guvi.dto.ScheduleCampaignRequest;
import org.guvi.model.CampaignLogModel;
import org.guvi.model.CampaignModel;
import org.guvi.model.CampaignStatus;
import org.guvi.service.CampaignService;
import org.guvi.service.SchedulingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CampaignController.class)
@AutoConfigureMockMvc(addFilters = false)
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CampaignService campaignService;

    @MockBean
    private SchedulingService schedulingService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void create_ShouldReturnCreatedCampaign() throws Exception {

        CreateCampaign request = new CreateCampaign(
                "Summer Sale",
                "Discount Offer",
                "50% OFF",
                "ml1"
        );

        CampaignModel response = new CampaignModel(
                "1",
                "Summer Sale",
                "Discount Offer",
                "50% OFF",
                "ml1",
                CampaignStatus.DRAFT
        );

        when(campaignService.create(any(CreateCampaign.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Summer Sale"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void update_ShouldReturnUpdatedCampaign() throws Exception {

        CreateCampaign request = new CreateCampaign(
                "Updated Campaign",
                "Updated Subject",
                "Updated Content",
                "ml1"
        );

        CampaignModel response = new CampaignModel(
                "1",
                "Updated Campaign",
                "Updated Subject",
                "Updated Content",
                "ml1",
                CampaignStatus.DRAFT
        );

        when(campaignService.update(eq("1"), any(CreateCampaign.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/campaigns/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Updated Campaign"));
    }

    @Test
    void schedule_ShouldReturnScheduledCampaign() throws Exception {

        ScheduleCampaignRequest request =
                new ScheduleCampaignRequest();

        request.setId("1");
        request.setScheduledTime(
                Instant.now().plusSeconds(3600)
        );

        CampaignModel response = new CampaignModel(
                "1",
                "Campaign",
                "Subject",
                "Content",
                "ml1",
                CampaignStatus.SCHEDULED
        );

        response.setScheduledAt(request.getScheduledTime());

        when(campaignService.scheduleCampaign(
                any(ScheduleCampaignRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/campaigns/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("SCHEDULED"));
    }

    @Test
    void getAllCampaigns_ShouldReturnPageOfCampaigns() throws Exception {

        CampaignModel campaign = new CampaignModel(
                "1",
                "Summer Sale",
                "Subject",
                "Content",
                "ml1",
                CampaignStatus.DRAFT
        );

        Page<CampaignModel> page =
                new PageImpl<>(List.of(campaign));

        when(campaignService.getCampaigns(
                eq(CampaignStatus.DRAFT),
                eq("Summer"),
                any(PageRequest.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/campaigns")
                        .param("status", "DRAFT")
                        .param("search", "Summer")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id")
                        .value("1"))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Summer Sale"));
    }

    @Test
    void getAllLogs_ShouldReturnLogs() throws Exception {

        CampaignLogModel log = new CampaignLogModel(
                "1",
                "campaign1",
                100,
                List.of("a@test.com", "b@test.com"),
                LocalDateTime.now()
        );

        when(schedulingService.getAllLogs())
                .thenReturn(List.of(log));

        mockMvc.perform(get("/api/campaigns/logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value("1"))
                .andExpect(jsonPath("$[0].campaignId")
                        .value("campaign1"))
                .andExpect(jsonPath("$[0].totalRecipients")
                        .value(100));
    }
}