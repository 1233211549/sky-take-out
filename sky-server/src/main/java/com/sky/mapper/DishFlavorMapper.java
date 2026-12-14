package com.sky.mapper;

import com.sky.annotation.Autofill;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

     /**
      * 插入想要的口味
      * @param flavors
      */
     void insert(List<DishFlavor> flavors);

     /**
      * 根据菜品id将对应菜品口味删除
      * @param FlovorId
      */
     @Delete("delete from Dish_flavor where dish_id = #{id}")
     void deleteById(Long FlovorId);

     /**
      * 批量删除菜品口味
      * @param ids
      */
     void deletebatchByDishId(List<Long> ids);

     /**
      * 根据id查询对应菜品口味
      * @param id
      * @return
      */
     @Select("select * from dish_flavor where dish_id =#{id}")
     List<DishFlavor> selectByDishId(Long id);

}
