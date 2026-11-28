package com.keldorn.phenylalaninecalculatorapi.service;

import com.keldorn.phenylalaninecalculatorapi.constant.ApiResponses;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.Food;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.FoodType;
import com.keldorn.phenylalaninecalculatorapi.domain.entity.User;
import com.keldorn.phenylalaninecalculatorapi.dto.food.FoodRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.food.FoodResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.food.PagedFoodResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.params.PaginationRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.params.QueryRequest;
import com.keldorn.phenylalaninecalculatorapi.exception.CannotEditResourceException;
import com.keldorn.phenylalaninecalculatorapi.exception.InvalidRSQLException;
import com.keldorn.phenylalaninecalculatorapi.mapper.FoodMapper;
import com.keldorn.phenylalaninecalculatorapi.repository.FoodRepository;
import com.keldorn.phenylalaninecalculatorapi.utils.FoodQueryParamsUtil;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cz.jirutka.rsql.parser.RSQLParserException;
import io.github.perplexhub.rsql.UnknownPropertyException;

@Slf4j
@Service
@RequiredArgsConstructor
public class FoodService {

    private final UserService userService;
    private final FoodRepository foodRepository;
    private final FoodReadService foodReadService;
    private final FoodTypeReadService foodTypeReadService;

    @Transactional(readOnly = true)
    public FoodResponse findById(Long id) {
        log.debug("Finding Food By Id: {}", id);
        UUID currentUserId = userService.getCurrentUserId();
        return FoodMapper.INSTANCE.toModel(foodReadService.findByIdOrThrow(id, currentUserId), currentUserId);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "foodPages", key = "{#queryRequest, #paginationRequest, @userService.getCurrentUserId()}")
    public PagedFoodResponse findAll(QueryRequest queryRequest, PaginationRequest paginationRequest) {
        log.debug("Finding All Foods");
        PageRequest pageRequest = PageRequest.of(paginationRequest.getPage(), paginationRequest.getSize());
        try {
            UUID currentUserId = userService.getCurrentUserId();
            Specification<Food> querySpecification = FoodQueryParamsUtil.createQuerySpecification(
                    queryRequest, currentUserId);
            Page<Food> response = foodRepository.findAll(querySpecification, pageRequest);
            return FoodMapper.INSTANCE.toModel(response, currentUserId);
        } catch (RSQLParserException | IllegalArgumentException | InvalidDataAccessApiUsageException |
                 PropertyReferenceException | UnknownPropertyException _) {
            log.debug("Invalid query or sort parameters provided query='{}', sort='{}'",
                    queryRequest.getQuery(), queryRequest.getSort());
            throw new InvalidRSQLException("Invalid query or sort parameters");
        }
    }

    @Transactional
    @CacheEvict(value = "foodPages", allEntries = true)
    public FoodResponse save(FoodRequest request) {
        log.debug("Saving Food");
        Food food = FoodMapper.INSTANCE.toEntity(request);
        addUserToFood(food);
        if (request.foodTypeId() != null) {
            addTypeToFood(food, request);
        }
        if (request.phenylalanine() == null) {
            updatePhenylalanine(food);
        }
        return FoodMapper.INSTANCE.toModel(foodRepository.save(food), userService.getCurrentUserId());
    }

    @Transactional
    @CacheEvict(value = "foodPages", allEntries = true)
    public FoodResponse update(Long id, FoodRequest request) {
        log.debug("Updating Food By Id: {}", id);
        UUID currentUserId = userService.getCurrentUserId();
        Food food = foodReadService.findByIdOrThrow(id, currentUserId);
        FoodMapper.INSTANCE.updateEntity(request, food);
        if (request.foodTypeId() != null) {
            addTypeToFood(food, request);
        } else {
            food.setFoodType(null);
        }
        if (request.phenylalanine() == null) {
            updatePhenylalanine(food);
        }
        canEditOrThrow(currentUserId, food.getUser() != null ? food.getUser().getUserId() : null);
        return FoodMapper.INSTANCE.toModel(foodRepository.save(food), currentUserId);
    }

    @Transactional
    @CacheEvict(value = "foodPages", allEntries = true)
    public void deleteById(Long id) {
        log.debug("Deleting Food By Id: {}", id);
        UUID currentUserId = userService.getCurrentUserId();
        Food food = foodReadService.findByIdOrThrow(id, currentUserId);
        canEditOrThrow(currentUserId, food.getUser() != null ? food.getUser().getUserId() : null);
        foodRepository.delete(food);
    }

    private void addTypeToFood(Food food, FoodRequest request) {
        log.debug("Adding Food Type To Food. Food Type Id: {}", request.foodTypeId());
        FoodType foodType = foodTypeReadService.findByIdOrThrow(request.foodTypeId());
        food.setFoodType(foodType);
    }

    private void addUserToFood(Food food) {
        log.debug("Adding Current User to Food");
        User user = userService.getCurrentUserReference();
        food.setUser(user);
    }

    private void updatePhenylalanine(Food food) {
        if (food.getFoodType().getMultiplier() != null) {
            BigDecimal updated = food.getProtein()
                    .multiply(BigDecimal.valueOf(food.getFoodType().getMultiplier()));
            food.setPhenylalanine(updated);
        }
    }

    private void canEditOrThrow(@NotNull UUID currentUserId, @Nullable UUID resourceUserId) {
        if (!currentUserId.equals(resourceUserId)) {
            throw new CannotEditResourceException(ApiResponses.UNOWNED_RESOURCE_RESPONSE);
        }
    }

}
