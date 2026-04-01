package com.v3rser.emaillistener.repository;

import com.v3rser.emaillistener.model.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
}