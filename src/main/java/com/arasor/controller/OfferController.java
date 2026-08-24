package com.arasor.controller;

import com.arasor.dto.MessageRequest;
import com.arasor.dto.MessageResponse;
import com.arasor.dto.MyOfferResponse;
import com.arasor.dto.OfferCreateRequest;
import com.arasor.dto.OfferResponse;
import com.arasor.enums.OfferStatus;
import com.arasor.service.AuthService;
import com.arasor.service.MessageService;
import com.arasor.service.OfferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;
    private final MessageService messageService;
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<OfferResponse> createOffer(@Valid @RequestBody OfferCreateRequest request) {
        OfferResponse response = offerService.createOffer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/demand/{demandId}")
    public ResponseEntity<List<OfferResponse>> getOffersByDemand(
            @PathVariable Long demandId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(offerService.getOffersByDemand(demandId, currentUserId));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<OfferResponse> acceptOffer(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(offerService.acceptOffer(id, userId));
    }

    /**
     * Teklif durumu guncelleme (satici: CANCELLED, alici: ACCEPTED/REJECTED).
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OfferResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam OfferStatus status,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(offerService.updateOfferStatus(id, status, currentUserId));
    }

    /**
     * Alici gelen ilk temas istegini onaylar/reddeder.
     */
    @PatchMapping("/{id}/contact")
    public ResponseEntity<OfferResponse> respondToContact(
            @PathVariable Long id,
            @RequestParam boolean approve,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(offerService.respondToContact(id, currentUserId, approve));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<MyOfferResponse>> getMyOffers(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(offerService.getMyOffers(currentUserId));
    }

    @GetMapping("/{offerId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @PathVariable Long offerId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(messageService.getMessages(offerId, currentUserId));
    }

    @PostMapping("/{offerId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable Long offerId,
            @Valid @RequestBody MessageRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long senderId = authService.getUserId(authorization);
        MessageResponse response = messageService.sendMessage(offerId, senderId, request.getContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
