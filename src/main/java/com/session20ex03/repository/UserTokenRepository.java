package com.session20ex03.repository;

import com.session20ex03.entity.AppUser;
import com.session20ex03.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {

    Optional<UserToken> findByRefreshToken(String refreshToken);

    List<UserToken> findAllByUserAndExpiredFalseAndRevokedFalse(AppUser user);
}
