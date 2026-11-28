package com.keldorn.phenylalaninecalculatorapi.mapper;

import com.keldorn.phenylalaninecalculatorapi.domain.entity.FoodType;
import com.keldorn.phenylalaninecalculatorapi.dto.foodtype.FoodTypeRequest;
import com.keldorn.phenylalaninecalculatorapi.dto.foodtype.FoodTypeResponse;
import com.keldorn.phenylalaninecalculatorapi.dto.foodtype.PagedFoodTypeResponse;

import java.util.UUID;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring")
public interface FoodTypeMapper {

    FoodTypeMapper INSTANCE = Mappers.getMapper(FoodTypeMapper.class);

    @Mapping(source = ".", target = "page")
    @Mapping(source = "content", target = "content")
    PagedFoodTypeResponse toModel(Page<FoodType> savedPost, @Context UUID currentUserId);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "multiplier", target = "multiplier")
    @Mapping(target = "canEdit", expression = "java(canEdit(foodType, currentUserId))")
    FoodTypeResponse toModel(FoodType foodType, @Context UUID currentUserId);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    FoodType toEntity(FoodTypeRequest foodTypeRequest);

    default boolean canEdit(FoodType foodType, UUID currentUserId) {
        return foodType.getUser() != null && foodType.getUser().getUserId().equals(currentUserId);
    }

}
