package com.chitlink.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "messages")
public class Message {

    @Id
    private String id;

    private String senderId;

    private String receiverId;

    private String encryptedMessage; // AES encrypted content

    private Date timestamp = new Date();

    private boolean delivered = false;

    private boolean read = false;

    private Date deliveredAt;

    private Date readAt;

    private String type = "TEXT"; // TEXT, IMAGE, FILE
}
