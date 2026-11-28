package com.keldorn.phenylalaninecalculatorapi.repository;

import com.keldorn.phenylalaninecalculatorapi.domain.entity.User;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("SELECT u.dailyLimit FROM User u WHERE u.userId = :userId")
    Optional<BigDecimal> findDailyLimitByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query(value = "INSERT IGNORE INTO users (user_id, created_at, updated_at) " +
            "VALUES (:userId, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6))", nativeQuery = true)
    void insertIfNotExists(@Param("userId") String userId);

}
