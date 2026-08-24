package com.arasor.repository;

import com.arasor.entity.ConversationState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationStateRepository extends JpaRepository<ConversationState, Long> {

    Optional<ConversationState> findByUserIdAndOfferId(Long userId, Long offerId);

    List<ConversationState> findByUserId(Long userId);
}
