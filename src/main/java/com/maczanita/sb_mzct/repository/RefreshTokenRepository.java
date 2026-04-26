package com.maczanita.sb_mzct.repository;

import com.maczanita.sb_mzct.entity.RefreshTokenEntity;
import com.maczanita.sb_mzct.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    Optional<RefreshTokenEntity> findByToken(String token);
    Optional<RefreshTokenEntity> findByUser(UserEntity user);
}
