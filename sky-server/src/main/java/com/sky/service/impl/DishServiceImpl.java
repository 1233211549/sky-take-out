package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.MealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service

public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private MealDishMapper mealDishMapper;

    /**
     * 新增菜品
     *
     * @param dishDTO
     */
    @Override
    public void addDishWithFlavor(DishDTO dishDTO) {
        val dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        //插入一条菜品数据
        dishMapper.insert(dish);

        //插入多个口味数据
        val flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            flavors.forEach(flavor -> {
                flavor.setDishId(dish.getId());
            });
            dishFlavorMapper.insert(flavors);
        }
    }

    /**
     * 菜品分页
     *
     * @param dishPageQueryDTO
     */
    @Override
    public PageResult pageHelper(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.page(dishPageQueryDTO);
        log.info("page.getTotal():{}", page.getTotal());
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 批量删除菜品
     *
     * @param ids
     */
    @Override
    public void deleteBatches(List<Long> ids) {
        //如果商品起售则不能删除
        ids.forEach(id -> {
            Dish dish = dishMapper.selectById(id);
            if (dish.getStatus().equals(StatusConstant.ENABLE)) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        });
        //如果商品和套餐关联则不能删
        List<Long> mdids = mealDishMapper.getMealDishIdByDishId(ids);
        if (mdids != null && mdids.size() > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //将对应商品删除
//        ids.forEach(id -> {
//            dishMapper.deleteById(id);
//            //将对应商品口味删除
//            dishFlavorMapper.deleteById(id);
//        });
        //批量删除
        dishMapper.deleteBatchById(ids);
        dishFlavorMapper.deletebatchByDishId(ids);
    }

    /**
     * 编辑菜品
     *
     * @param id
     * @return
     */
    @Override
    public DishVO editDish(Long id) {
        //查询对应的菜品信息
        Dish dish = dishMapper.selectById(id);
        log.info("editDish:当时到发疯似的}", dish);
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        //查询菜品口味
        List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(id);
        //将口味封装到VO
        dishVO.setFlavors(flavors);
        //返回菜品信息
        return dishVO;
    }

    /**
     * 更新菜品信息
     * @param dishDTO
     */
    @Override
    public void updateDishWithFlavor(DishDTO dishDTO) {
        //更新菜品
        val dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.update(dish);
        //删除菜品口味
        dishFlavorMapper.deleteById(dishDTO.getId());
        //重新获取菜品口味并更新
        val flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            flavors.forEach(flavor -> {
                flavor.setDishId(dishDTO.getId());
            });
            dishFlavorMapper.insert(flavors);
        }
    }

    /**
     * 根据分类id查询菜品列表
     * @param categoryId
     * @return
     */
    @Override
    public List<DishVO> getListByCategoryId(Long categoryId) {
        return dishMapper.getListByCategoryId(categoryId);
    }

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 更改菜品状态
     * @param status
     */
    @Override
    public void updateStatus(Integer status, Long id) {
        val build = Dish.builder()
                .id(id)
                .status(status).build();
        dishMapper.update(build);
    }
}
