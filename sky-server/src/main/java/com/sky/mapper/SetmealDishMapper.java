package com.sky.mapper;

import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.xmlbeans.impl.xb.xmlconfig.Extensionconfig;

import java.util.List;

@Mapper
public interface SetmealDishMapper {

    /**
     * 新增套餐菜品信息
     * @param setmealDish
     */
    void insertsetmealDish(List<SetmealDish> setmealDish);

    /**
     * 根据套餐id删除套餐菜品信息
     * @param setmeal
     */
    @Delete("delete from setmeal_dish where setmeal_id =#{id}")
    void deletemealDishById(Setmeal setmeal);

    /**
     * 根据套餐id批量删除套餐菜品信息
     * @param ids
     */
    void deletemealDIshBymeadIds(List<Long> ids);

    /**
     * 修改套餐菜品信息
     * @param setmealDishes
     */

}
