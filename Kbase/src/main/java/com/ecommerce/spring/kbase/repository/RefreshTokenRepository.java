package com.ecommerce.spring.kbase.repository;

import com.ecommerce.spring.kbase.model.RefreshToken;
import com.ecommerce.spring.kbase.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    Boolean existsByToken(String token);

    Optional<RefreshToken> findByUser(User user);
    @Transactional
    void deleteByUser(User user);
}

