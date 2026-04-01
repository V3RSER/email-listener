package com.v3rser.emaillistener.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class UserToken {

    @Id
    @GeneratedValue
    private Long id;

    private String email;
    private String accessToken;

}