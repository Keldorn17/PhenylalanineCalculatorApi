package com.keldorn.phenylalaninecalculatorapi.repository;

import com.keldorn.phenylalaninecalculatorapi.annotation.MySQLRepositoryTest;
import com.keldorn.phenylalaninecalculatorapi.annotation.RepositoryCleanUp;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.User;
import com.keldorn.phenylalaninecalculatorapi.factory.TestEntityFactory;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@RepositoryCleanUp
@MySQLRepositoryTest
class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.save(TestEntityFactory.user());
    }

    @Test
    void findDailyLimitByUserId_shouldReturnDailyLimit() {
        Optional<BigDecimal> dailyLimit = userRepository.findDailyLimitByUserId(TestEntityFactory.DEFAULT_USER_ID);
        Assertions.assertThat(dailyLimit).isPresent();
        Assertions.assertThat(dailyLimit.get()).isEqualByComparingTo(TestEntityFactory.DEFAULT_BIG_DECIMAL_VALUE);
    }

    @Test
    void findDailyLimitByUserId_shouldReturnEmptyOptional_whenUserNotFound() {
        Optional<BigDecimal> dailyLimit = userRepository.findDailyLimitByUserId(UUID.randomUUID());
        Assertions.assertThat(dailyLimit).isEmpty();
    }

    @Test
    void insertIfNotExists_shouldInsertNewUserAndIgnoreDuplicates() {
        UUID newUserId = UUID.randomUUID();
        userRepository.insertIfNotExists(newUserId.toString());
        userRepository.insertIfNotExists(newUserId.toString());

        Optional<User> created = userRepository.findById(newUserId);
        Assertions.assertThat(created).isPresent();
        Assertions.assertThat(created.get().getDailyLimit()).isNull();
    }

}
