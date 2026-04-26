package org.guvi.controller;

import jakarta.validation.Valid;
import org.guvi.dto.AddRemoveSubDTO;
import org.guvi.dto.CreateMailingList;
import org.guvi.dto.GetMailingListsResponse;
import org.guvi.model.MailingListModel;
import org.guvi.model.SubscriptionModel;
import org.guvi.service.MailingListService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mailinglists")
public class MailingListController {

    private final MailingListService mailingListService;

    public MailingListController(MailingListService mailingListService) {
        this.mailingListService = mailingListService;
    }

    @PostMapping
    public ResponseEntity<MailingListModel> create(
            @Valid @RequestBody CreateMailingList req) {

        MailingListModel created = mailingListService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/sub")
    public ResponseEntity<SubscriptionModel> addSubscriber(
            @PathVariable String id,
            @Valid @RequestBody AddRemoveSubDTO req) {

        SubscriptionModel sub = mailingListService.addSub(id, req);
        return ResponseEntity.ok(sub);
    }

    @DeleteMapping("/{id}/sub")
    public ResponseEntity<SubscriptionModel> removeSubscriber(
            @PathVariable String id,
            @RequestBody AddRemoveSubDTO req) {

        SubscriptionModel sub = mailingListService.removeSub(id, req);

        return ResponseEntity.status(HttpStatus.OK).body(sub);
    }

    @GetMapping
    public ResponseEntity<List<GetMailingListsResponse>> getAll() {

        return ResponseEntity.ok(
                mailingListService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetMailingListsResponse> getById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                mailingListService.getById(id)
        );
    }
}