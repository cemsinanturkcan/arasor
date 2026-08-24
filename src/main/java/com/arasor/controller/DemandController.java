package com.arasor.controller;

import com.arasor.dto.DemandCreateRequest;
import com.arasor.dto.DemandResponse;
import com.arasor.enums.DemandStatus;
import com.arasor.enums.DemandType;
import com.arasor.service.AuthService;
import com.arasor.service.DemandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/demands")
@RequiredArgsConstructor
public class DemandController {

    private final DemandService demandService;
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<DemandResponse> createDemand(@Valid @RequestBody DemandCreateRequest request) {
        DemandResponse response = demandService.createDemand(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<DemandResponse>> getDemands(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) DemandType type,
            @RequestParam(required = false) DemandStatus status,
            Pageable pageable) {
        Page<DemandResponse> page = demandService.getDemands(keyword, category, city, type, status, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/mine")
    public ResponseEntity<List<DemandResponse>> getMyDemands(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(demandService.getDemandsByUser(currentUserId));
    }

    /**
     * Herkese acik vitrin: kullanicinin acik arama talepleri.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DemandResponse>> getUserDemands(@PathVariable Long userId) {
        return ResponseEntity.ok(demandService.getOpenDemandsByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DemandResponse> getDemandById(@PathVariable Long id) {
        return ResponseEntity.ok(demandService.getDemandById(id));
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<DemandResponse> closeDemand(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(demandService.closeDemand(id, userId));
    }
}
