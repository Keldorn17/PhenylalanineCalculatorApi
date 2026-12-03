package com.keldorn.phenylalaninecalculatorapi.mapper;

import com.keldorn.phenylalaninecalculatorapi.domain.entity.Food;
import com.keldorn.phenylalaninecalculatorapi.dto.food.FoodRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.food.FoodResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.food.PagedFoodResponse;

import java.util.UUID;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring")
public interface FoodMapper {

    FoodMapper INSTANCE = Mappers.getMapper(FoodMapper.class);

    @Mapping(source = ".", target = "page")
    @Mapping(source = "content", target = "content")
    PagedFoodResponse toModel(Page<Food> savedPost, @Context UUID currentUserId);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "fat", target = "fat")
    @Mapping(source = "salt", target = "salt")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "fiber", target = "fiber")
    @Mapping(source = "sodium", target = "sodium")
    @Mapping(source = "sugars", target = "sugars")
    @Mapping(source = "protein", target = "protein")
    @Mapping(source = "calories", target = "calories")
    @Mapping(source = "private", target = "isPrivate")
    @Mapping(source = "saturatedFat", target = "saturatedFat")
    @Mapping(source = "foodType.name", target = "foodTypeName")
    @Mapping(source = "carbohydrates", target = "carbohydrates")
    @Mapping(source = "phenylalanine", target = "phenylalanine")
    @Mapping(source = "foodType.multiplier", target = "multiplier")
    @Mapping(source = "containsGelatin", target = "containsGelatin")
    @Mapping(source = "containsAspartame", target = "containsAspartame")
    @Mapping(target = "canEdit", expression = "java(canEdit(food, currentUserId))")
    FoodResponse toModel(Food food, @Context UUID currentUserId);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "foodType", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    @Mapping(target = "foodConsumption", ignore = true)
    @Mapping(source = "fat", target = "fat")
    @Mapping(source = "salt", target = "salt")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "fiber", target = "fiber")
    @Mapping(source = "sodium", target = "sodium")
    @Mapping(source = "sugars", target = "sugars")
    @Mapping(source = "protein", target = "protein")
    @Mapping(source = "calories", target = "calories")
    @Mapping(source = "saturatedFat", target = "saturatedFat")
    @Mapping(source = "carbohydrates", target = "carbohydrates")
    @Mapping(source = "phenylalanine", target = "phenylalanine")
    @Mapping(target = "isPrivate", expression = "java(Boolean.TRUE.equals(request.isPrivate()))")
    @Mapping(target = "containsGelatin", expression = "java(Boolean.TRUE.equals(request.containsGelatin()))")
    @Mapping(target = "containsAspartame", expression = "java(Boolean.TRUE.equals(request.containsAspartame()))")
    Food toEntity(FoodRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "foodType", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "foodConsumption", ignore = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "fat", target = "fat")
    @Mapping(source = "salt", target = "salt")
    @Mapping(source = "fiber", target = "fiber")
    @Mapping(source = "sugars", target = "sugars")
    @Mapping(source = "sodium", target = "sodium")
    @Mapping(source = "protein", target = "protein")
    @Mapping(source = "calories", target = "calories")
    @Mapping(source = "saturatedFat", target = "saturatedFat")
    @Mapping(source = "carbohydrates", target = "carbohydrates")
    @Mapping(source = "phenylalanine", target = "phenylalanine")
    @Mapping(target = "private", expression = "java(Boolean.TRUE.equals(request.isPrivate()))")
    @Mapping(target = "containsGelatin", expression = "java(Boolean.TRUE.equals(request.containsGelatin()))")
    @Mapping(target = "containsAspartame", expression = "java(Boolean.TRUE.equals(request.containsAspartame()))")
    void updateEntity(FoodRequest request, @MappingTarget Food food);

    default boolean canEdit(Food food, UUID currentUserId) {
        return food.getUser() != null && food.getUser().getUserId().equals(currentUserId);
    }

}
