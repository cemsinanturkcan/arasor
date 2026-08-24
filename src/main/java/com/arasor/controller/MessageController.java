package com.arasor.controller;

import com.arasor.dto.ConversationResponse;
import com.arasor.service.AuthService;
import com.arasor.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final AuthService authService;

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationResponse>> getConversations(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(messageService.getConversations(currentUserId));
    }

    @PatchMapping("/conversations/{offerId}/archive")
    public ResponseEntity<ConversationResponse> setArchived(
            @PathVariable Long offerId,
            @RequestParam boolean archived,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(messageService.setConversationArchived(offerId, currentUserId, archived));
    }

    /**
     * Yeniden iletisim istegi gonderme (karsi tarafa onaya dusen istek).
     */
    @PostMapping("/conversations/{offerId}/reopen-request")
    public ResponseEntity<ConversationResponse> sendReopenRequest(
            @PathVariable Long offerId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(messageService.sendReopenRequest(offerId, currentUserId));
    }

    /**
     * Gelen yeniden iletisim istegini onaylama/reddetme.
     */
    @PatchMapping("/conversations/{offerId}/reopen-request")
    public ResponseEntity<ConversationResponse> respondReopenRequest(
            @PathVariable Long offerId,
            @RequestParam boolean approve,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(messageService.respondReopenRequest(offerId, currentUserId, approve));
    }
}
