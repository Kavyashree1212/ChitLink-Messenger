package com.chitlink.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    private String password; // BCrypt hashed

    private String fullName;

    private String profilePicture;

    private boolean verified = false;

    private String verificationSource; // instagram, linkedin, etc.

    private boolean active = true;

    private Date createdAt = new Date();

    private Date updatedAt = new Date();

    private Date lastSeen;
}
