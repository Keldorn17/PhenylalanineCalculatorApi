package com.keldorn.phenylalaninecalculatorapi.service;

import com.keldorn.phenylalaninecalculatorapi.repository.FoodConsumptionRepository;
import com.keldorn.phenylalaninecalculatorapi.repository.FoodRepository;
import com.keldorn.phenylalaninecalculatorapi.repository.FoodTypeRepository;
import com.keldorn.phenylalaninecalculatorapi.repository.UserRepository;

import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteUserAssociationsService {

    private final FoodRepository foodRepository;
    private final FoodTypeRepository foodTypeRepository;
    private final FoodConsumptionRepository foodConsumptionRepository;
    private final UserRepository userRepository;

    @Transactional
    public void deleteUserAndAssociations(UUID userId) {
        int foodCount = foodRepository.deleteFoodWhenUserDeleted(userId);
        log.debug("Removed food associations {}, for user: {}", foodCount, userId);
        int foodTypeCount = foodTypeRepository.deleteFoodTypeWhenUserDeleted(userId);
        log.debug("Removed food type associations {}, for user: {}", foodTypeCount, userId);
        int foodConsumptionCount = foodConsumptionRepository.deleteFoodConsumptionByUserId(userId);
        log.debug("Deleted food consumption {}, for user {}", foodConsumptionCount, userId);
        userRepository.deleteById(userId);
        log.debug("Deleted user profile {}", userId);
    }

}
