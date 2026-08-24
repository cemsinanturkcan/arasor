package com.arasor.controller;

import com.arasor.dto.OfferCreateRequest;
import com.arasor.dto.OfferResponse;
import com.arasor.service.OfferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    @PostMapping
    public ResponseEntity<OfferResponse> createOffer(@Valid @RequestBody OfferCreateRequest request) {
        OfferResponse response = offerService.createOffer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/demand/{demandId}")
    public ResponseEntity<List<OfferResponse>> getOffersByDemand(@PathVariable Long demandId) {
        return ResponseEntity.ok(offerService.getOffersByDemand(demandId));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<OfferResponse> acceptOffer(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(offerService.acceptOffer(id, userId));
    }
}
