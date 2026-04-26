package org.guvi.controller;

import jakarta.validation.Valid;
import org.guvi.dto.CreateCampaign;
import org.guvi.dto.ScheduleCampaignRequest;
import org.guvi.model.CampaignLogModel;
import org.guvi.model.CampaignModel;
import org.guvi.model.CampaignStatus;
import org.guvi.service.CampaignService;
import org.guvi.service.SchedulingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;
    private final SchedulingService schedulingService;

    public CampaignController(CampaignService campaignService, SchedulingService schedulingService) {
        this.campaignService = campaignService;
        this.schedulingService = schedulingService;
    }

    @PostMapping
    public ResponseEntity<CampaignModel> create(
            @Valid @RequestBody CreateCampaign req) {

        CampaignModel created = campaignService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CampaignModel> update(
            @PathVariable String id,
            @Valid @RequestBody CreateCampaign req) {

        CampaignModel updated = campaignService.update(id, req);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/schedule")
    public ResponseEntity<CampaignModel> schedule(
            @Valid @RequestBody ScheduleCampaignRequest req) {

        CampaignModel scheduled = campaignService.scheduleCampaign(req);
        return ResponseEntity.ok(scheduled);
    }

    @GetMapping
    public ResponseEntity<Page<CampaignModel>> getAllCampaigns(
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<CampaignModel> result =
                campaignService.getCampaigns(status, search, pageable);

        return ResponseEntity.ok(result);
    }
    @GetMapping("/logs")
    public ResponseEntity<List<CampaignLogModel>> getAllLogs() {
        List<CampaignLogModel> logs = schedulingService.getAllLogs();
        return ResponseEntity.ok(logs);
    }
}
