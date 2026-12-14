package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MealDishMapper {

    /**
     * 通过菜品id查询对应的meal_dish表中的id
     * @param dishId
     * @return
     */
    public List<Long> getMealDishIdByDishId(List<Long> dishId);
}
