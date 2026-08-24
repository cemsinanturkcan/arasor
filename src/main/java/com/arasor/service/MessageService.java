package com.arasor.service;

import com.arasor.dto.ConversationResponse;
import com.arasor.dto.MessageResponse;
import com.arasor.entity.ConversationState;
import com.arasor.entity.Message;
import com.arasor.entity.Offer;
import com.arasor.entity.ReopenRequest;
import com.arasor.entity.User;
import com.arasor.enums.OfferStatus;
import com.arasor.exception.BadRequestException;
import com.arasor.exception.ResourceNotFoundException;
import com.arasor.repository.ConversationStateRepository;
import com.arasor.repository.MessageRepository;
import com.arasor.repository.OfferRepository;
import com.arasor.repository.ReopenRequestRepository;
import com.arasor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MessageService {

    private static final Set<OfferStatus> FINALIZED_STATUSES =
            Set.of(OfferStatus.CANCELLED, OfferStatus.REJECTED, OfferStatus.COMPLETED);

    private final MessageRepository messageRepository;
    private final OfferRepository offerRepository;
    private final UserRepository userRepository;
    private final ConversationStateRepository conversationStateRepository;
    private final ReopenRequestRepository reopenRequestRepository;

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

        if (FINALIZED_STATUSES.contains(offer.getStatus())) {
            throw new BadRequestException("Bu teklif sonlandırıldı. Sohbet salt-okunur olarak arşive alındı.");
        }

        // Ilk temas modeli: satici, alici onaylayana dek serbest mesaj atamaz.
        if (!isContactApproved(offer)) {
            throw new BadRequestException("Sohbet henüz aktif değil: alıcının kontak onayı bekleniyor");
        }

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
     * Giris yapmis kullanicinin alici veya satici oldugu tum teklifleri,
     * karsi taraf bilgisi ve son mesaj ozetiyle listeler.
     */
    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(Long currentUserId) {
        if (currentUserId == null) {
            throw new BadRequestException("Konuşmaları görebilmek için giriş yapmalısınız");
        }

        return offerRepository.findOffersInvolvingUser(currentUserId).stream()
                .map(offer -> toConversationResponse(offer, currentUserId))
                .sorted(Comparator.comparing(
                        ConversationResponse::getLastMessageTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    /**
     * Eski kayitlarda contactStatus null -> onaylanmis kabul edilir.
     */
    public boolean isContactApproved(Offer offer) {
        return offer.getContactStatus() == null || "APPROVED".equals(offer.getContactStatus());
    }

    private ConversationResponse toConversationResponse(Offer offer, Long currentUserId) {
        boolean iAmSeller = offer.getSeller().getId().equals(currentUserId);
        User otherParty = iAmSeller ? offer.getDemand().getUser() : offer.getSeller();

        Message lastMessage = messageRepository
                .findTopByOfferIdOrderByCreatedAtDesc(offer.getId())
                .orElse(null);

        boolean archived = conversationStateRepository.findByUserIdAndOfferId(currentUserId, offer.getId())
                .map(ConversationState::isArchived)
                .orElse(false);

        ReopenRequest pendingRequest = reopenRequestRepository
                .findByOfferIdAndStatus(offer.getId(), "PENDING")
                .orElse(null);

        return ConversationResponse.builder()
                .offerId(offer.getId())
                .demandId(offer.getDemand().getId())
                .demandTitle(offer.getDemand().getTitle() != null
                        ? offer.getDemand().getTitle()
                        : "Başlıksız Talep #" + offer.getDemand().getId())
                .otherPartyId(otherParty.getId())
                .otherPartyName(otherParty.getName())
                .otherPartyPhone(otherParty.getPhone())
                .myRole(iAmSeller ? "SELLER" : "BUYER")
                .offerStatus(offer.getStatus())
                .archived(archived)
                .contactStatus(offer.getContactStatus() == null ? "APPROVED" : offer.getContactStatus())
                .contactTemplate(offer.getContactTemplate())
                .price(offer.getPrice())
                .reopenRequestPending(pendingRequest != null)
                .reopenRequestByMe(pendingRequest != null && pendingRequest.getRequesterId().equals(currentUserId))
                .lastMessage(lastMessage != null ? lastMessage.getContent() : null)
                .lastMessageTime(lastMessage != null ? lastMessage.getCreatedAt() : null)
                .build();
    }

    /**
     * Sonlanan/arşivlenen sohbet icin karsi tarafa "Yeniden İletişim İsteği" gonderir.
     */
    @Transactional
    public ConversationResponse sendReopenRequest(Long offerId, Long currentUserId) {
        Offer offer = getAuthorizedOffer(offerId, currentUserId);

        boolean offerFinalized = FINALIZED_STATUSES.contains(offer.getStatus());
        boolean conversationArchived = conversationStateRepository
                .findByUserIdAndOfferId(currentUserId, offer.getId())
                .map(ConversationState::isArchived)
                .orElse(false);

        if (!offerFinalized && !conversationArchived) {
            throw new BadRequestException("Sohbet zaten aktif, yeniden iletişim isteğine gerek yok");
        }

        if (reopenRequestRepository.findByOfferIdAndStatus(offerId, "PENDING").isPresent()) {
            throw new BadRequestException("Bu teklif için bekleyen bir iletişim isteği zaten var");
        }

        User requester = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));
        Long targetId = offer.getSeller().getId().equals(currentUserId)
                ? offer.getDemand().getUser().getId()
                : offer.getSeller().getId();

        reopenRequestRepository.save(ReopenRequest.builder()
                .offerId(offer.getId())
                .requesterId(requester.getId())
                .targetId(targetId)
                .status("PENDING")
                .build());

        return toConversationResponse(offer, currentUserId);
    }

    /**
     * Isteği KARSİ taraf onaylar/reddeder. Onayda teklif tekrar PENDING olur ve
     * her iki tarafin arsiv durumu kaldirilir; sohbet yeniden aktiflesir.
     */
    @Transactional
    public ConversationResponse respondReopenRequest(Long offerId, Long currentUserId, boolean approve) {
        Offer offer = getAuthorizedOffer(offerId, currentUserId);

        ReopenRequest request = reopenRequestRepository.findByOfferIdAndStatus(offerId, "PENDING")
                .orElseThrow(() -> new BadRequestException("Bekleyen bir iletişim isteği bulunamadı"));

        if (!request.getTargetId().equals(currentUserId)) {
            throw new BadRequestException("Bu isteğe yalnızca karşı taraf yanıt verebilir");
        }

        request.setStatus(approve ? "APPROVED" : "REJECTED");
        reopenRequestRepository.save(request);

        if (approve) {
            offer.setStatus(OfferStatus.PENDING);
            offerRepository.save(offer);
            unarchiveBothSides(offer.getId(), offer.getSeller().getId(), offer.getDemand().getUser().getId());
        }

        return toConversationResponse(offer, currentUserId);
    }

    private void unarchiveBothSides(Long offerId, Long sellerId, Long buyerId) {
        unarchiveSingle(offerId, sellerId);
        unarchiveSingle(offerId, buyerId);
    }

    private void unarchiveSingle(Long offerId, Long userId) {
        ConversationState state = conversationStateRepository
                .findByUserIdAndOfferId(userId, offerId)
                .orElse(null);
        if (state != null && state.isArchived()) {
            state.setArchived(false);
            conversationStateRepository.save(state);
        }
    }

    /**
     * Kullaniciya ozel sohbet arsivleme (aktif/arşiv sekmesi).
     */
    @Transactional
    public ConversationResponse setConversationArchived(Long offerId, Long currentUserId, boolean archived) {
        Offer offer = getAuthorizedOffer(offerId, currentUserId);

        ConversationState state = conversationStateRepository
                .findByUserIdAndOfferId(currentUserId, offer.getId())
                .orElseGet(() -> ConversationState.builder()
                        .userId(currentUserId)
                        .offerId(offer.getId())
                        .build());

        state.setArchived(archived);
        conversationStateRepository.save(state);

        return toConversationResponse(offer, currentUserId);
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
