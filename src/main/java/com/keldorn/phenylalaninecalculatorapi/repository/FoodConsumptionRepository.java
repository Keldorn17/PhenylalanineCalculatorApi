package com.keldorn.phenylalaninecalculatorapi.repository;

import com.keldorn.phenylalaninecalculatorapi.domain.entity.FoodConsumption;
import com.keldorn.phenylalaninecalculatorapi.repository.projection.DailyIntakeProjection;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FoodConsumptionRepository extends JpaRepository<FoodConsumption, Long> {

    @EntityGraph(attributePaths = {"food"})
    @Query("FROM FoodConsumption fc WHERE fc.user.userId = :userId AND fc.consumedAt >= :start AND fc.consumedAt < " +
            ":end")
    Page<FoodConsumption> findAllByUserAndConsumedAtBetween(@Param("userId") UUID userId,
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end,
            Pageable pageable);

    @EntityGraph(attributePaths = {"food", "user"})
    Optional<FoodConsumption> findByIdAndUser_UserId(Long id, UUID userId);

    @Modifying
    @Query("DELETE FROM FoodConsumption fc WHERE fc.user.userId = ?1")
    int deleteFoodConsumptionByUserId(UUID userId);

    @Query("""
            SELECT
                COALESCE(SUM(fc.phenylalanineAmount), 0) AS consumedPhenylalanine,
                COALESCE(SUM(f.calories * fc.amount) / 100, 0) AS calories,
                COALESCE(SUM(f.protein * fc.amount) / 100, 0) AS protein,
                COALESCE(SUM(f.fat * fc.amount) / 100, 0) AS fat,
                COALESCE(SUM(f.saturatedFat * fc.amount) / 100, 0) AS saturatedFat,
                COALESCE(SUM(f.carbohydrates * fc.amount) / 100, 0) AS carbohydrates,
                COALESCE(SUM(f.sugars * fc.amount) / 100, 0) AS sugars,
                COALESCE(SUM(f.fiber * fc.amount) / 100, 0) AS fiber,
                COALESCE(SUM(f.salt * fc.amount) / 100, 0) AS salt,
                COALESCE(SUM(f.sodium * fc.amount) / 100, 0) AS sodium,
                COALESCE(SUM(CASE WHEN f.containsAspartame = true THEN 1L ELSE 0L END), 0L) AS aspartameEntryCount,
                COALESCE(SUM(CASE WHEN f.containsGelatin = true THEN 1L ELSE 0L END), 0L) AS gelatinEntryCount
            FROM FoodConsumption fc
            LEFT JOIN fc.food f
            WHERE fc.user.userId = :userId
              AND fc.consumedAt >= :startOfDay
              AND fc.consumedAt < :endOfDay
            """)
    DailyIntakeProjection calculateDailyIntake(@Param("userId") UUID userId,
            @Param("startOfDay") ZonedDateTime startOfDay,
            @Param("endOfDay") ZonedDateTime endOfDay);

}
