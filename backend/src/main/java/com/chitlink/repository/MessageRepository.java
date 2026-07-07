package com.chitlink.repository;

import com.chitlink.model.Message;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {
    List<Message> findBySenderIdAndReceiverIdOrderByTimestampAsc(String senderId, String receiverId);
    List<Message> findByReceiverIdAndDeliveredFalse(String receiverId);
    List<Message> findByReceiverIdOrderByTimestampDesc(String receiverId);
}
