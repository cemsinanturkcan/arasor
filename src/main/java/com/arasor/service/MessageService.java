package com.arasor.service;

import com.arasor.dto.MessageResponse;
import com.arasor.entity.Message;
import com.arasor.entity.Offer;
import com.arasor.entity.User;
import com.arasor.exception.BadRequestException;
import com.arasor.exception.ResourceNotFoundException;
import com.arasor.repository.MessageRepository;
import com.arasor.repository.OfferRepository;
import com.arasor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final OfferRepository offerRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(Long offerId, Long currentUserId) {
        Offer offer = getAuthorizedOffer(offerId, currentUserId);
        return messageRepository.findByOfferIdOrderByCreatedAtAsc(offer.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MessageResponse sendMessage(Long offerId, Long senderId, String content) {
        if (senderId == null) {
            throw new BadRequestException("Mesaj gönderebilmek için giriş yapmalısınız");
        }
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Mesaj boş olamaz");
        }

        Offer offer = getAuthorizedOffer(offerId, senderId);
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User", senderId));

        Message message = Message.builder()
                .offer(offer)
                .sender(sender)
                .content(content.trim())
                .build();

        return toResponse(messageRepository.save(message));
    }

    /**
     * Sadece talebin sahibi (alici) ve teklifin sahibi (satici) mesajlasmaya erisebilir.
     */
    private Offer getAuthorizedOffer(Long offerId, Long currentUserId) {
        if (currentUserId == null) {
            throw new BadRequestException("Bu işlem için giriş yapmalısınız");
        }

        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", offerId));

        boolean isSeller = offer.getSeller().getId().equals(currentUserId);
        boolean isBuyer = offer.getDemand().getUser().getId().equals(currentUserId);

        if (!isSeller && !isBuyer) {
            throw new BadRequestException("Bu teklifin mesajlaşmasına erişim yetkiniz yok");
        }
        return offer;
    }

    private MessageResponse toResponse(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .offerId(message.getOffer().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getName())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
