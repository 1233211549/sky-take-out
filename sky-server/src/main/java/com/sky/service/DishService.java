package com.sky.service;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import org.springframework.stereotype.Service;

import java.util.List;


public interface DishService {
    /**
     * 新增菜品
     * @param dishDTO
     */
    void addDishWithFlavor(DishDTO dishDTO);

    /**
     * 菜品分页
     * @param dishPageQueryDTO
     * @return
     */
    PageResult pageHelper(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 批量删除菜品
     * @param ids
     */
    void deleteBatches(List<Long> ids);

    /**
     * 通过id查询菜品信息
     * @param id
     * @return
     */
    DishVO editDish(Long id);

    /**
     * 更新菜品
     * @param dishDTO
     */
    void updateDishWithFlavor(DishDTO dishDTO);


    /**
     * 根据分类查询菜品列表
     * @param categoryId
     * @return
     */
    List<DishVO> getListByCategoryId(Long categoryId);

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    List<DishVO> listWithFlavor(Dish dish);

    /**
     *
     * @param status
     */
    void updateStatus(Integer status,Long id);
}
