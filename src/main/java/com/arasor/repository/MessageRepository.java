package com.arasor.repository;

import com.arasor.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByOfferIdOrderByCreatedAtAsc(Long offerId);

    Optional<Message> findTopByOfferIdOrderByCreatedAtDesc(Long offerId);
}
